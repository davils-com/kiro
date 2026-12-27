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
import java.lang.foreign.Arena
import java.lang.foreign.MemorySegment
import java.lang.foreign.ValueLayout

@DavilsPlatformBinding
internal class WebKitPress {
    private val log = PressLog(onDropped = ObjectiveC::release)
    private var isRepeating: Boolean = false

    fun isWaiting(isOnPage: Boolean): Boolean {
        val event = ObjectiveC.ask(WebKit.application(), "currentEvent")
        val isPress = !ObjectiveC.isNil(event) && ObjectiveC.number(event, "type") in buttons
        if (isRepeating || !isPress) return false
        val isKept = log.note(stamp = ObjectiveC.decimal(event, TIME), press = event.takeIf { isOnPage })
        if (isKept) ObjectiveC.tell(event, "retain")
        return true
    }

    fun replay(at: Long, container: MemorySegment, isOpen: Boolean) {
        val event = log.take(at) ?: return
        val isLast = log.isEmpty && isOpen
        try {
            if (isLast) repeat(event = event, window = ObjectiveC.ask(container, "window"))
            if (!isLast) hand(event = event, web = ObjectiveC.ask(ObjectiveC.ask(container, "subviews"), "firstObject"))
        } finally {
            ObjectiveC.release(event)
        }
    }

    fun forget() {
        log.clear()
    }

    private fun repeat(event: MemorySegment, window: MemorySegment) {
        val type = ObjectiveC.number(event, "type")
        val held = ObjectiveC.number(WebKit.type("NSEvent"), "pressedMouseButtons")
        val isHeld = held and (buttons[type] ?: 0L) != 0L
        isRepeating = true
        try {
            ObjectiveC.tell(window, SEND, event)
            if (!isHeld) ObjectiveC.tell(window, SEND, releaseOf(event = event, type = type + 1))
        } finally {
            isRepeating = false
        }
    }

    private fun hand(event: MemorySegment, web: MemorySegment) {
        val type = ObjectiveC.number(event, "type")
        val [press, release] = messages[type] ?: return
        ObjectiveC.tell(web, press, event)
        ObjectiveC.tell(web, release, releaseOf(event = event, type = type + 1))
    }

    private fun releaseOf(event: MemorySegment, type: Long): MemorySegment {
        val [across, up] = placeOf(event)
        return ObjectiveC.ask(
            WebKit.type("NSEvent"),
            "mouseEventWithType:location:modifierFlags:timestamp:windowNumber:context:eventNumber:clickCount:pressure:",
            type,
            across,
            up,
            ObjectiveC.number(event, "modifierFlags"),
            ObjectiveC.decimal(event, TIME),
            ObjectiveC.number(event, "windowNumber"),
            MemorySegment.NULL,
            ObjectiveC.number(event, "eventNumber"),
            ObjectiveC.number(event, "clickCount"),
            0.0,
        )
    }

    private fun placeOf(event: MemorySegment): List<Double> = Arena.ofConfined().use { arena ->
        val place = arena.allocate(ValueLayout.JAVA_DOUBLE, 2)
        val value = ObjectiveC.ask(event, "valueForKey:", ObjectiveC.string("locationInWindow"))
        ObjectiveC.tell(value, "getValue:size:", place, place.byteSize())
        place.toArray(ValueLayout.JAVA_DOUBLE).toList()
    }

    private companion object {
        const val TIME: String = "timestamp"
        const val SEND: String = "sendEvent:"
        val buttons: Map<Long, Long> = mapOf(1L to 1L, 3L to 2L)
        val messages: Map<Long, List<String>> = mapOf(
            1L to listOf("mouseDown:", "mouseUp:"),
            3L to listOf("rightMouseDown:", "rightMouseUp:"),
        )
    }
}
