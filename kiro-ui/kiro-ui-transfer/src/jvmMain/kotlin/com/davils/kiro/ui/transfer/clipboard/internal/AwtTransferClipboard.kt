/*
 * Copyright 2026 Davils
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.davils.kiro.ui.transfer.clipboard.internal

import com.davils.kiro.ui.transfer.TransferRefusal
import com.davils.kiro.ui.transfer.awt.internal.AwtTransferable
import com.davils.kiro.ui.transfer.awt.internal.ConcealedFlavors
import com.davils.kiro.ui.transfer.awt.internal.OwnerMark
import com.davils.kiro.ui.transfer.awt.internal.kindsOf
import com.davils.kiro.ui.transfer.awt.internal.readFrom
import com.davils.kiro.ui.transfer.clipboard.ClipboardFailure
import com.davils.kiro.ui.transfer.clipboard.ClipboardReceipt
import com.davils.kiro.ui.transfer.clipboard.TransferClipboard
import com.davils.kiro.ui.transfer.content.TransferContent
import com.davils.kiro.ui.transfer.content.TransferKind
import com.davils.kore.core.failure.isolated
import com.davils.kore.core.outcome.Outcome
import com.davils.kore.core.outcome.failureOrNull
import com.davils.kore.core.outcome.mapFailure
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.withTimeoutOrNull
import java.awt.datatransfer.Clipboard
import java.awt.datatransfer.Transferable
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

internal class AwtTransferClipboard(
    private val source: () -> Clipboard?,
    private val timeout: Duration = 5.seconds,
    private val pause: Duration = 25.milliseconds,
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
) : TransferClipboard {
    private val scope: CoroutineScope = CoroutineScope(dispatcher.limitedParallelism(1))

    @Volatile
    private var held: HeldClip? = null

    override suspend fun kinds(): Outcome<Set<TransferKind>, ClipboardFailure> = calling { clipboard ->
        val contents = clipboard.getContents(null)
        val own = contents?.let(::ownOf)
        Outcome.Success(own?.kinds ?: contents?.let(::kindsOf).orEmpty())
    }

    override suspend fun read(kinds: Set<TransferKind>): Outcome<TransferContent?, ClipboardFailure> =
        calling { clipboard ->
            val contents = clipboard.getContents(null)
            val found = contents?.let { source -> contentOf(source, kinds) }
            found?.mapFailure(::failureOf) ?: Outcome.Success(null)
        }

    override suspend fun write(
        content: TransferContent,
        isSensitive: Boolean,
    ): Outcome<ClipboardReceipt, ClipboardFailure> = calling { clipboard ->
        val mark = OwnerMark.next()
        OwnerMark.register()
        if (isSensitive) ConcealedFlavors.register()
        val copied = AwtTransferable.copied(content = content, isConcealed = isSensitive, mark = mark)
        clipboard.setContents(copied, null)
        held = HeldClip(mark = mark, content = content)
        Outcome.Success(ClipboardReceipt(omitted = emptySet(), isConcealed = isSensitive))
    }

    override suspend fun release(content: TransferContent): Outcome<Boolean, ClipboardFailure> =
        calling(isKeptUp = true) { clipboard ->
            val own = clipboard.getContents(null)?.let(::ownOf)
            val isHeld = own === content
            if (isHeld) empty(clipboard)
            Outcome.Success(isHeld)
        }

    override suspend fun clear(): Outcome<Unit, ClipboardFailure> = calling { clipboard ->
        empty(clipboard)
        Outcome.Success(Unit)
    }

    override fun toString(): String = "AwtTransferClipboard"

    private fun empty(clipboard: Clipboard) {
        clipboard.setContents(AwtTransferable.Empty, null)
        held = null
    }

    private fun ownOf(contents: Transferable): TransferContent? {
        val clip = held ?: return null
        return clip.content.takeIf { OwnerMark.of(contents) == clip.mark }
    }

    private fun contentOf(
        contents: Transferable,
        kinds: Set<TransferKind>,
    ): Outcome<TransferContent?, TransferRefusal> {
        val own = ownOf(contents) ?: return readFrom(transferable = contents, kinds = kinds)
        return Outcome.Success(own.takeIf { content -> content.kinds.any { kind -> kind in kinds } })
    }

    private suspend fun <T> calling(
        isKeptUp: Boolean = false,
        call: (Clipboard) -> Outcome<T, ClipboardFailure>,
    ): Outcome<T, ClipboardFailure> {
        val running = scope.async { persistent(call) }
        try {
            return withTimeoutOrNull(timeout) { running.await() } ?: Outcome.Failure(ClipboardFailure.Busy)
        } finally {
            if (!isKeptUp) running.cancel()
        }
    }

    private suspend fun <T> persistent(
        call: (Clipboard) -> Outcome<T, ClipboardFailure>,
    ): Outcome<T, ClipboardFailure> {
        repeat(ATTEMPTS) { round ->
            val answer = attempt(call)
            if (answer.failureOrNull() != ClipboardFailure.Busy) return answer
            delay(pause * (round + 1))
        }
        return Outcome.Failure(ClipboardFailure.Busy)
    }

    private fun <T> attempt(call: (Clipboard) -> Outcome<T, ClipboardFailure>): Outcome<T, ClipboardFailure> {
        val tried = isolated { source()?.let(call) ?: Outcome.Failure(ClipboardFailure.Unavailable) }
        return tried.getOrElse { cause -> Outcome.Failure(failureOf(cause)) }
    }

    private companion object {
        const val ATTEMPTS: Int = 5
    }
}

private fun failureOf(cause: Throwable): ClipboardFailure {
    if (cause is IllegalStateException) return ClipboardFailure.Busy
    return ClipboardFailure.Unavailable
}

private fun failureOf(refusal: TransferRefusal): ClipboardFailure = when (refusal) {
    TransferRefusal.TooLarge -> ClipboardFailure.TooLarge
    TransferRefusal.Unreadable -> ClipboardFailure.Unavailable
}
