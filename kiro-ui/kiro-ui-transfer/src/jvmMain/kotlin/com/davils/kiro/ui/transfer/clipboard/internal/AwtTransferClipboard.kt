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
import com.davils.kiro.ui.transfer.awt.internal.EncodedImages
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
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import java.awt.datatransfer.Clipboard
import java.awt.datatransfer.Transferable
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

private const val PIXELS: Long = 16_777_216L

internal class AwtTransferClipboard(
    private val source: () -> Clipboard?,
    private val timeout: Duration = 5.seconds,
    private val pause: Duration = 25.milliseconds,
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
) : TransferClipboard {
    private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + dispatcher.limitedParallelism(1))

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
    ): Outcome<ClipboardReceipt, ClipboardFailure> {
        val mark = OwnerMark.next()
        val written = calling(limit = timeFor(content = content, usual = timeout)) { clipboard ->
            OwnerMark.register()
            if (isSensitive) ConcealedFlavors.register()
            val copied = AwtTransferable.copied(content = content, isConcealed = isSensitive, mark = mark)
            clipboard.setContents(copied, null)
            held = HeldClip(mark = mark, content = content)
            Outcome.Success(ClipboardReceipt(omitted = emptySet(), isConcealed = isSensitive))
        }
        if (written.isFailure) takeBack(mark)
        return written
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

    private fun takeBack(mark: String) {
        scope.launch {
            val isHeld = held?.mark == mark
            if (isHeld) persistent(attempts = LONG) { clipboard -> release(clipboard = clipboard, mark = mark) }
        }
    }

    private fun release(clipboard: Clipboard, mark: String): Outcome<Boolean, ClipboardFailure> {
        val isHeld = clipboard.getContents(null)?.let(OwnerMark::of) == mark
        if (isHeld) empty(clipboard)
        return Outcome.Success(isHeld)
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
        limit: Duration = timeout,
        call: (Clipboard) -> Outcome<T, ClipboardFailure>,
    ): Outcome<T, ClipboardFailure> {
        val attempts = LONG.takeIf { isKeptUp } ?: ATTEMPTS
        val running = scope.async { persistent(attempts = attempts, call = call) }
        try {
            return withTimeoutOrNull(limit) { running.await() } ?: Outcome.Failure(ClipboardFailure.Busy)
        } finally {
            if (!isKeptUp) running.cancel()
        }
    }

    private suspend fun <T> persistent(
        attempts: Int,
        call: (Clipboard) -> Outcome<T, ClipboardFailure>,
    ): Outcome<T, ClipboardFailure> {
        repeat(attempts) { round ->
            val answer = attempt(call)
            if (answer.failureOrNull() != ClipboardFailure.Busy) return answer
            delay(pause * (round + 1))
        }
        return Outcome.Failure(ClipboardFailure.Busy)
    }

    private fun <T> attempt(call: (Clipboard) -> Outcome<T, ClipboardFailure>): Outcome<T, ClipboardFailure> {
        val _ = EncodedImages.register()
        val tried = isolated { source()?.let(call) ?: Outcome.Failure(ClipboardFailure.Unavailable) }
        return tried.getOrElse { cause -> Outcome.Failure(failureOf(cause)) }
    }

    private companion object {
        const val ATTEMPTS: Int = 5
        const val LONG: Int = 40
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

internal fun timeFor(content: TransferContent, usual: Duration): Duration {
    val pixels = content.image?.run { width.toLong() * height } ?: 0L
    return usual * (1 + (pixels / PIXELS).toInt())
}
