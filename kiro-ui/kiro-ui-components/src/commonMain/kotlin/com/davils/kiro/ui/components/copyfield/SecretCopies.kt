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

package com.davils.kiro.ui.components.copyfield

import com.davils.kiro.ui.transfer.clipboard.ClipboardFailure
import com.davils.kiro.ui.transfer.clipboard.ClipboardReceipt
import com.davils.kiro.ui.transfer.clipboard.TransferClipboard
import com.davils.kiro.ui.transfer.content.TransferContent
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.outcome.Outcome
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.time.Duration

/**
 * The secrets the controls for copying have written, which outlive the control that wrote them.
 *
 * @since 1.0.0
 */
@DavilsInternal
public val secretCopies: SecretCopies = SecretCopies()

/**
 * Writes secrets to a clipboard and takes them away again after a while.
 *
 * @since 1.0.0
 */
@DavilsInternal
public class SecretCopies internal constructor(dispatcher: CoroutineDispatcher = Dispatchers.Default) {
    private val holding = CoroutineScope(SupervisorJob() + dispatcher)

    /**
     * Writes [content] as a secret, which clipboard managers are asked to leave out, and releases it after [duration]
     * unless something else has replaced it by then.
     *
     * @param clipboard the clipboard.
     * @param content what is copied.
     * @param duration how long the content stays.
     * @return the receipt, or why nothing was written.
     * @since 1.0.0
     */
    public suspend fun write(
        clipboard: TransferClipboard,
        content: TransferContent,
        duration: Duration,
    ): Outcome<ClipboardReceipt, ClipboardFailure> = withContext(NonCancellable) {
        val written = clipboard.write(content = content, isSensitive = true)
        if (written.isSuccess) {
            val _ = holding.launch {
                delay(duration)
                val _ = clipboard.release(content)
            }
        }
        written
    }
}
