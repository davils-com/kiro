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

import com.davils.kiro.platform.foreign.Foreign
import com.davils.kiro.platform.foreign.macos.ObjectiveC
import com.davils.kiro.platform.foreign.macos.ObjectiveMethod
import com.davils.kiro.platform.foreign.releaseAll
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.annotation.DavilsPlatformBinding
import java.lang.foreign.MemorySegment
import java.lang.foreign.ValueLayout

@DavilsPlatformBinding
internal object WebKitKeys {
    private const val RELEASE: String = "keyUp:"
    private const val EVENT: Int = 2

    private val parent: MemorySegment by lazy { WebKit.type("WKWebView") }

    val type: MemorySegment by lazy {
        val function = Foreign.callback(List(EVENT + 1) { ValueLayout.ADDRESS }) { arguments ->
            release(arguments)
            null
        }
        val method = ObjectiveMethod(message = RELEASE, types = "v@:@", function = function)
        ObjectiveC.extend(name = "KiroWebView", parent = parent, methods = listOf(method))
    }

    private fun release(arguments: Array<Any?>) {
        val view = arguments[0] as? MemorySegment ?: return
        val event = arguments[EVENT] as? MemorySegment ?: return
        releaseAll(
            { ObjectiveC.tell(view, RELEASE, event, parent = parent) },
            { tell(view, event) },
        )
    }

    private fun tell(view: MemorySegment, event: MemorySegment) {
        val window = ObjectiveC.ask(view, "window")
        if (ObjectiveC.isNil(window)) return
        val content = ObjectiveC.ask(window, "contentView")
        if (content.address() != view.address()) ObjectiveC.tell(content, RELEASE, event)
    }
}
