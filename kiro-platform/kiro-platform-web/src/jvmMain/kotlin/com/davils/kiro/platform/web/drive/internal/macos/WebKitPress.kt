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
import java.util.concurrent.atomic.AtomicReference

@DavilsPlatformBinding
internal class WebKitPress {
    private val missed = AtomicReference<MemorySegment>()
    private var cleared: Double = 0.0

    fun isWaiting(): Boolean {
        val event = ObjectiveC.ask(WebKit.application(), "currentEvent")
        val isPress = !ObjectiveC.isNil(event) && ObjectiveC.number(event, "type") in buttons
        if (!isPress || ObjectiveC.decimal(event, TIME) == cleared) return false
        missed.getAndSet(ObjectiveC.ask(event, "retain"))?.let(ObjectiveC::release)
        return true
    }

    fun replay() {
        val event = missed.getAndSet(null) ?: return
        try {
            repeat(event)
        } finally {
            ObjectiveC.release(event)
        }
    }

    private fun repeat(event: MemorySegment) {
        cleared = ObjectiveC.decimal(event, TIME)
        val type = ObjectiveC.number(event, "type")
        val held = ObjectiveC.number(WebKit.type("NSEvent"), "pressedMouseButtons")
        val isHeld = held and (buttons[type] ?: 0L) != 0L
        if (!isHeld) post(releaseOf(event = event, type = type + 1))
        post(event)
    }

    fun forget() {
        missed.getAndSet(null)?.let(ObjectiveC::release)
    }

    private fun post(event: MemorySegment) {
        ObjectiveC.tell(WebKit.application(), "postEvent:atStart:", event, WebKit.flag(true))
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
        val buttons: Map<Long, Long> = mapOf(1L to 1L, 3L to 2L)
    }
}
