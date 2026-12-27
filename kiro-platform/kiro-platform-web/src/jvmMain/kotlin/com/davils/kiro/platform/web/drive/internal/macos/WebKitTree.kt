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
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.annotation.DavilsPlatformBinding
import com.davils.kore.core.failure.isolated
import java.lang.foreign.MemorySegment
import java.lang.foreign.ValueLayout
import java.util.concurrent.ConcurrentHashMap

@DavilsPlatformBinding
internal object WebKitTree {
    private const val CHILDREN: String = "accessibilityChildren"

    private val types = ConcurrentHashMap<Long, Boolean>()

    fun join(window: MemorySegment, web: MemorySegment) {
        val type = ObjectiveC.ask(window, "class")
        val isJoined = types.computeIfAbsent(type.address()) { ObjectiveC.amend(type = type, method = methodOf(type)) }
        if (isJoined) ObjectiveC.tell(web, "setAccessibilityParent:", window)
    }

    private fun methodOf(type: MemorySegment): ObjectiveMethod {
        val parent = ObjectiveC.ask(type, "superclass")
        val pointer = ValueLayout.ADDRESS
        val function = Foreign.callback(listOf(pointer, pointer), pointer) { arguments ->
            val window = arguments[0] as? MemorySegment ?: MemorySegment.NULL
            childrenOf(window = window, parent = parent)
        }
        return ObjectiveMethod(message = CHILDREN, types = "@@:", function = function)
    }

    private fun childrenOf(window: MemorySegment, parent: MemorySegment): MemorySegment {
        val known = ObjectiveC.inherited(receiver = window, parent = parent, message = CHILDREN)
        return isolated { joined(window = window, known = known) }.getOrDefault(known)
    }

    private fun joined(window: MemorySegment, known: MemorySegment): MemorySegment {
        val views = ObjectiveC.ask(ObjectiveC.ask(window, "contentView"), "subviews")
        val containers = WebKit.elementsOf(views).filter(WebKitContainer::isShown)
        return containers.fold(known) { children, container ->
            val web = ObjectiveC.ask(ObjectiveC.ask(container, "subviews"), "firstObject")
            val isKnown = ObjectiveC.flag(children, "containsObject:", web)
            children.takeIf { isKnown } ?: ObjectiveC.ask(children, "arrayByAddingObject:", web)
        }
    }
}
