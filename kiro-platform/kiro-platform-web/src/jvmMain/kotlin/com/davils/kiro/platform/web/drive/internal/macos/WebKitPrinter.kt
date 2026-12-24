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
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.annotation.DavilsPlatformBinding
import java.lang.foreign.MemorySegment

@DavilsPlatformBinding
internal object WebKitPrinter {
    private const val WIDTH: Double = 595.0
    private const val HEIGHT: Double = 842.0
    private const val RUN: String = "runOperationModalForWindow:delegate:didRunSelector:contextInfo:"

    fun print(view: MemorySegment) {
        val window = ObjectiveC.ask(view, "window")
        if (ObjectiveC.isNil(window)) return
        val settings = ObjectiveC.ask(WebKit.type("NSPrintInfo"), "sharedPrintInfo")
        val operation = ObjectiveC.ask(view, "printOperationWithPrintInfo:", settings)
        val nothing = MemorySegment.NULL
        ObjectiveC.tell(ObjectiveC.ask(operation, "view"), "setFrameSize:", WIDTH, HEIGHT)
        ObjectiveC.tell(operation, RUN, window, nothing, nothing, nothing)
    }
}
