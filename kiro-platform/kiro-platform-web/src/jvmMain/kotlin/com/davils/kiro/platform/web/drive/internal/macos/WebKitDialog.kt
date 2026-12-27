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

@file:OptIn(DavilsInternal::class)

package com.davils.kiro.platform.web.drive.internal.macos

import com.davils.kiro.platform.foreign.macos.ObjectiveC
import com.davils.kiro.platform.web.page.WebDialogKind
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.annotation.DavilsPlatformBinding
import java.lang.foreign.MemorySegment
import java.util.concurrent.atomic.AtomicReference

@DavilsPlatformBinding
internal class WebKitDialog(
    val kind: WebDialogKind,
    val text: MemorySegment,
    val suggestion: MemorySegment,
    val frame: MemorySegment,
    handler: MemorySegment,
) {
    private val waiting = AtomicReference<MemorySegment>(ObjectiveC.ask(handler, "copy"))

    fun answer(answer: String?) {
        val handler = waiting.getAndSet(null) ?: return
        try {
            tell(handler = handler, answer = answer)
        } finally {
            ObjectiveC.release(handler)
        }
    }

    private fun tell(handler: MemorySegment, answer: String?) {
        when (kind) {
            WebDialogKind.Message -> ObjectiveC.run(handler)
            WebDialogKind.Question -> ObjectiveC.run(handler, WebKit.flag(answer != null))
            WebDialogKind.Input -> ObjectiveC.run(handler, answer?.let(ObjectiveC::string) ?: MemorySegment.NULL)
        }
    }
}
