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
import com.davils.kore.core.outcome.Outcome
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlin.time.Duration

/**
 * Puts a secret, such as a password, on the clipboard and takes it off again after [duration], unless another content
 * has replaced it meanwhile.
 *
 * It returns once the content is gone, so call it in a coroutine that lives long enough, such as one of the
 * application. When that coroutine is cancelled, the content leaves the clipboard at once.
 *
 * A browser lets a page empty the clipboard only while it has the focus, and some only right after the person acted.
 * When it refuses, the answer is [ClipboardFailure.Kept] and the clipboard is emptied as soon as the person comes back
 * to the page, unless the application writes something else before that or the person copies something on the page.
 *
 * @param content the secret.
 * @param duration how long the clipboard holds it.
 * @return what became of the content, [ClipboardFailure.Kept] when the clipboard took it and did not let go of it, or
 * why the clipboard did not take it.
 * @since 1.0.0
 */
public suspend fun TransferClipboard.hold(
    content: TransferContent,
    duration: Duration,
): Outcome<ClipboardReceipt, ClipboardFailure> {
    var released: Outcome<Boolean, ClipboardFailure> = Outcome.Success(false)
    val written = try {
        val taken = write(content = content, isSensitive = true)
        if (taken.isSuccess) delay(duration)
        taken
    } finally {
        withContext(NonCancellable) { released = release(content) }
    }
    if (written.isFailure || released.isSuccess) return written
    return Outcome.Failure(ClipboardFailure.Kept)
}
