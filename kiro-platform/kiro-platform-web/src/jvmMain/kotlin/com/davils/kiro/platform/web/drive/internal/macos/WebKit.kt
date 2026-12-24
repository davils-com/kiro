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
import com.davils.kiro.platform.web.address.WebOrigin
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.annotation.DavilsPlatformBinding
import java.lang.foreign.MemorySegment
import java.lang.foreign.SymbolLookup

@DavilsPlatformBinding
internal object WebKit {
    private const val LIBRARY: String = "/System/Library/Frameworks/WebKit.framework/WebKit"

    private val library: SymbolLookup by lazy { Foreign.library(LIBRARY) }

    fun type(name: String): MemorySegment {
        val _ = library
        val found = ObjectiveC.type(name)
        check(!ObjectiveC.isNil(found)) { "WebKit has no $name here" }
        return found
    }

    fun create(name: String): MemorySegment = ObjectiveC.ask(ObjectiveC.ask(type(name), "alloc"), "init")

    fun flag(isSet: Boolean): Int = 1.takeIf { isSet } ?: 0

    fun url(text: String): MemorySegment = ObjectiveC.ask(type("NSURL"), "URLWithString:", ObjectiveC.string(text))

    fun id(text: String): MemorySegment {
        val allocated = ObjectiveC.ask(type("NSUUID"), "alloc")
        val made = ObjectiveC.ask(allocated, "initWithUUIDString:", ObjectiveC.string(text))
        return ObjectiveC.autoreleased(made)
    }

    fun textOf(receiver: MemorySegment, message: String): String? {
        if (ObjectiveC.isNil(receiver)) return null
        return ObjectiveC.text(ObjectiveC.ask(receiver, message))
    }

    fun addressOf(owner: MemorySegment): String {
        if (ObjectiveC.isNil(owner)) return ""
        return textOf(ObjectiveC.ask(owner, "URL"), "absoluteString").orEmpty()
    }

    fun originOf(frame: MemorySegment): WebOrigin? {
        if (ObjectiveC.isNil(frame)) return null
        return originIn(ObjectiveC.ask(frame, "securityOrigin"))
    }

    fun originIn(origin: MemorySegment): WebOrigin? {
        val scheme = textOf(origin, "protocol") ?: return null
        val host = textOf(origin, "host").orEmpty()
        val port = ObjectiveC.number(origin, "port").takeIf { number -> number > 0 }
        return WebOrigin.parse("$scheme://$host" + port?.let { number -> ":$number" }.orEmpty())
    }

    fun elementsOf(array: MemorySegment): List<MemorySegment> =
        List(ObjectiveC.number(array, "count").toInt()) { index ->
            ObjectiveC.ask(array, "objectAtIndex:", index.toLong())
        }

    fun isAble(receiver: MemorySegment, message: String): Boolean =
        ObjectiveC.flag(receiver, "respondsToSelector:", ObjectiveC.selector(message))

    fun isTold(receiver: MemorySegment, message: String): Boolean =
        isAble(receiver = receiver, message = message) && ObjectiveC.flag(receiver, message)

    fun application(): MemorySegment = ObjectiveC.ask(type("NSApplication"), "sharedApplication")
}
