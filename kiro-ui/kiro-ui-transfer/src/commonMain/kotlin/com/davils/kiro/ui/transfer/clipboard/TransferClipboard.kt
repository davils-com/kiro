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

package com.davils.kiro.ui.transfer.clipboard

import com.davils.kiro.ui.transfer.content.TransferContent
import com.davils.kiro.ui.transfer.content.TransferKind
import com.davils.kore.core.outcome.Outcome

/**
 * The clipboard, for texts, links, images, files and objects of the application.
 *
 * Every call says why it failed, and none blocks the thread of the user interface. A browser hands its clipboard over
 * only on a secure page, with the focus and after the person acted, and may ask them first.
 *
 * Thread-safe. A composable takes it from [LocalTransferClipboard].
 *
 * @since 1.0.0
 */
public interface TransferClipboard {
    /**
     * Tells which forms the clipboard offers, without reading them. A browser may ask the person for it like for
     * [read].
     *
     * @return the forms, none for an empty clipboard, or why they are unknown.
     * @since 1.0.0
     */
    public suspend fun kinds(): Outcome<Set<TransferKind>, ClipboardFailure>

    /**
     * Reads the clipboard. Its content is untrusted, as [TransferContent] describes.
     *
     * @param kinds the forms to read; ask only for those you need, because a large image takes time.
     * @return the content, `null` when the clipboard has none of [kinds], or why it was not read, such as
     * [ClipboardFailure.Unavailable] for a form that was announced and not handed over.
     * @since 1.0.0
     */
    public suspend fun read(
        kinds: Set<TransferKind> = TransferKind.entries.toSet(),
    ): Outcome<TransferContent?, ClipboardFailure>

    /**
     * Replaces what is on the clipboard.
     *
     * @param content the new content.
     * @param isSensitive whether the content is secret, such as a password: the history of the clipboard and its
     * synchronization with other devices are then asked to leave it out. Every running program can still read it, so
     * [hold] it only as long as necessary.
     * @return what became of the content, or why the clipboard did not take it. A content the clipboard takes only
     * after this said that it is [ClipboardFailure.Busy] is taken off again.
     * @since 1.0.0
     */
    public suspend fun write(
        content: TransferContent,
        isSensitive: Boolean = false,
    ): Outcome<ClipboardReceipt, ClipboardFailure>

    /**
     * Empties the clipboard if it still holds [content], the very object that was written. A browser does not tell
     * whose content it holds and is emptied in any case.
     *
     * @param content the content that was written.
     * @return whether the clipboard was emptied, or why it was not.
     * @since 1.0.0
     */
    public suspend fun release(content: TransferContent): Outcome<Boolean, ClipboardFailure>

    /**
     * Empties the clipboard, whoever filled it. After [ClipboardFailure.Busy] it may still become empty.
     *
     * @return nothing, or why the clipboard was not emptied.
     * @since 1.0.0
     */
    public suspend fun clear(): Outcome<Unit, ClipboardFailure>
}
