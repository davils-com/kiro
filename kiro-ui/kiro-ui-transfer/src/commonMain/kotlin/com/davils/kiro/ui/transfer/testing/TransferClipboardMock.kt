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

package com.davils.kiro.ui.transfer.testing

import com.davils.kiro.ui.transfer.clipboard.ClipboardFailure
import com.davils.kiro.ui.transfer.clipboard.ClipboardReceipt
import com.davils.kiro.ui.transfer.clipboard.TransferClipboard
import com.davils.kiro.ui.transfer.content.TransferContent
import com.davils.kiro.ui.transfer.content.TransferKind
import com.davils.kore.core.outcome.Outcome

/**
 * A [TransferClipboard] for tests that keeps its content in memory and never touches the one of the system.
 *
 * Provide it through [com.davils.kiro.ui.transfer.clipboard.LocalTransferClipboard]. Not thread-safe.
 *
 * @property content what is on the clipboard, or `null` for nothing.
 * @property failure what every call answers instead of doing its work, or `null` for a clipboard that works.
 * @since 1.0.0
 */
public class TransferClipboardMock(
    public var content: TransferContent? = null,
    public var failure: ClipboardFailure? = null,
) : TransferClipboard {
    /**
     * Whether [content] was written as a secret.
     *
     * @since 1.0.0
     */
    public var isSensitive: Boolean = false
        private set

    override suspend fun kinds(): Outcome<Set<TransferKind>, ClipboardFailure> = answer {
        content?.kinds.orEmpty()
    }

    override suspend fun read(kinds: Set<TransferKind>): Outcome<TransferContent?, ClipboardFailure> =
        answer { content?.takeIf { held -> held.kinds.any { kind -> kind in kinds } } }

    override suspend fun write(
        content: TransferContent,
        isSensitive: Boolean,
    ): Outcome<ClipboardReceipt, ClipboardFailure> = answer {
        this.content = content
        this.isSensitive = isSensitive
        ClipboardReceipt(omitted = emptySet(), isConcealed = isSensitive)
    }

    override suspend fun release(content: TransferContent): Outcome<Boolean, ClipboardFailure> = answer {
        val isHeld = this.content === content
        if (isHeld) this.content = null
        isHeld
    }

    override suspend fun clear(): Outcome<Unit, ClipboardFailure> = answer { content = null }

    private inline fun <T> answer(call: () -> T): Outcome<T, ClipboardFailure> {
        val refused = failure ?: return Outcome.Success(call())
        return Outcome.Failure(refused)
    }
}
