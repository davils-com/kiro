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
import com.davils.kiro.platform.foreign.builtOn
import com.davils.kiro.platform.foreign.macos.ObjectiveC
import com.davils.kiro.platform.foreign.macos.ObjectiveMethod
import com.davils.kiro.platform.foreign.releaseAll
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.annotation.DavilsPlatformBinding
import java.lang.foreign.MemorySegment
import java.lang.foreign.ValueLayout
import java.util.concurrent.ConcurrentHashMap

@DavilsPlatformBinding
internal object WebKitContainer {
    private const val COMMAND: Long = 1L shl 20
    private const val SHIFT: Long = 1L shl 17
    private const val MODIFIERS: Long = COMMAND or SHIFT or (1L shl 18) or (1L shl 19)
    private const val EVENT: Int = 2
    private const val ACROSS: Int = 2
    private const val DOWN: Int = 3

    private val open = ConcurrentHashMap<Long, Boolean>()
    private val missed = ConcurrentHashMap<Long, WebKitPress>()
    private val leaving = ConcurrentHashMap<Long, (Boolean) -> Unit>()

    private val commands: Map<Pair<Long, String?>, String> = mapOf(
        COMMAND to "c" to "copy:",
        COMMAND to "x" to "cut:",
        COMMAND to "v" to "paste:",
        COMMAND to "a" to "selectAll:",
        COMMAND to "z" to "undo:",
        COMMAND or SHIFT to "z" to "redo:",
    )

    private val parent: MemorySegment by lazy { WebKit.type("NSView") }

    private val type: MemorySegment by lazy {
        val pointer = ValueLayout.ADDRESS
        val number = ValueLayout.JAVA_DOUBLE
        val answer = ValueLayout.JAVA_BYTE
        val agreed = 1.toByte()
        val touched = listOf(pointer, pointer, number, number)
        val hit = Foreign.callback(parameters = touched, result = pointer, action = ::hit)
        val key = Foreign.callback(listOf(pointer, pointer, pointer), answer) { arguments ->
            WebKit.flag(run(arguments)).toByte()
        }
        val yes = Foreign.callback(parameters = listOf(pointer, pointer), result = answer, refusal = agreed) { agreed }
        val become = Foreign.callback(
            parameters = listOf(pointer, pointer),
            result = answer,
            refusal = agreed,
        ) { arguments ->
            leave(arguments)
            agreed
        }
        val methods = listOf(
            ObjectiveMethod(message = "acceptsFirstResponder", types = "B@:", function = yes),
            ObjectiveMethod(message = "canBecomeKeyView", types = "B@:", function = yes),
            ObjectiveMethod(message = "becomeFirstResponder", types = "B@:", function = become),
            ObjectiveMethod(message = "hitTest:", types = "@@:{CGPoint=dd}", function = hit),
            ObjectiveMethod(message = "isFlipped", types = "B@:", function = yes),
            ObjectiveMethod(message = "performKeyEquivalent:", types = "B@:@", function = key),
        )
        ObjectiveC.extend(name = "KiroWebContainer", parent = parent, methods = methods)
    }

    fun create(): MemorySegment {
        val container = ObjectiveC.ask(ObjectiveC.ask(type, "alloc"), "init")
        builtOn({ ObjectiveC.release(container) }) {
            ObjectiveC.tell(container, "setWantsLayer:", WebKit.flag(true))
            ObjectiveC.tell(container, "setClipsToBounds:", WebKit.flag(true))
        }
        open[container.address()] = false
        missed[container.address()] = WebKitPress()
        return container
    }

    fun isShown(view: MemorySegment): Boolean =
        ObjectiveC.flag(view, "isKindOfClass:", type) && !ObjectiveC.flag(view, "isHidden")

    fun reach(container: MemorySegment, isOpen: Boolean) {
        val _ = open.replace(container.address(), isOpen)
    }

    fun replay(container: MemorySegment) {
        missed[container.address()]?.replay()
    }

    fun dispose(container: MemorySegment) {
        open.remove(container.address())
        val _ = leaving.remove(container.address())
        val press = missed.remove(container.address())
        releaseAll({ press?.forget() }, { ObjectiveC.release(container) })
    }

    fun onLeave(container: MemorySegment, action: (Boolean) -> Unit) {
        leaving[container.address()] = action
    }

    private fun leave(arguments: Array<Any?>) {
        val container = arguments[0] as? MemorySegment ?: MemorySegment.NULL
        val event = ObjectiveC.ask(WebKit.application(), "currentEvent")
        val held = ObjectiveC.number(event, "modifierFlags").takeUnless { ObjectiveC.isNil(event) } ?: 0L
        leaving[container.address()]?.invoke(held and SHIFT != 0L)
    }

    private fun hit(arguments: Array<Any?>): MemorySegment {
        val container = arguments[0] as? MemorySegment ?: MemorySegment.NULL
        val isWaiting = missed[container.address()]?.isWaiting() == true
        if (isWaiting || open[container.address()] != true) return MemorySegment.NULL
        val across = arguments[ACROSS] as? Double ?: 0.0
        val down = arguments[DOWN] as? Double ?: 0.0
        return ObjectiveC.inherited(receiver = container, parent = parent, message = "hitTest:", across, down)
    }

    private fun run(arguments: Array<Any?>): Boolean {
        val container = arguments[0] as? MemorySegment ?: MemorySegment.NULL
        val event = arguments[EVENT] as? MemorySegment ?: MemorySegment.NULL
        val focused = ObjectiveC.ask(ObjectiveC.ask(container, "window"), "firstResponder")
        val isView = ObjectiveC.flag(focused, "isKindOfClass:", parent)
        if (!isView || !ObjectiveC.flag(focused, "isDescendantOf:", container)) return false
        val held = ObjectiveC.number(event, "modifierFlags") and MODIFIERS
        val letter = WebKit.textOf(event, "charactersIgnoringModifiers")?.lowercase()
        return commands[held to letter]?.let { command -> send(command = command, sender = container) } == true
    }

    private fun send(command: String, sender: MemorySegment): Boolean {
        val selector = ObjectiveC.selector(command)
        return ObjectiveC.flag(WebKit.application(), "sendAction:to:from:", selector, MemorySegment.NULL, sender)
    }
}
