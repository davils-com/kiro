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

package com.davils.kiro.platform.web.fixture

import com.davils.kiro.platform.foreign.Foreign
import com.davils.kiro.platform.foreign.macos.ObjectiveC
import com.davils.kiro.platform.foreign.macos.ObjectiveMethod
import com.davils.kiro.platform.web.drive.WebSurface
import com.davils.kiro.platform.web.drive.internal.macos.MainThread
import com.davils.kiro.platform.web.drive.internal.macos.WebKit
import com.davils.kiro.platform.web.drive.internal.macos.WebKitGeometry
import com.davils.kiro.platform.web.page.WebPage
import com.davils.kiro.platform.web.view.NativeView
import com.davils.kiro.platform.web.view.ViewBounds
import com.davils.kore.core.annotation.DavilsInternal
import io.kotest.matchers.nulls.shouldNotBeNull
import java.lang.foreign.MemorySegment
import java.lang.foreign.ValueLayout
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicLong
import java.util.concurrent.atomic.AtomicReference

internal class MacWindow private constructor(private val window: MemorySegment) {
    private val number = AtomicLong()
    private val last = AtomicLong()

    val handle: Long = window.address()

    val right: ViewBounds = ViewBounds(left = HALF, top = 0.0, width = HALF, height = SIDE)

    fun viewOf(page: WebPage): NativeView = ((page as? WebSurface)?.surface as? NativeView).shouldNotBeNull()

    suspend fun heights(): List<Double> = MainThread.run {
        val views = WebKit.elementsOf(ObjectiveC.ask(content(), "subviews"))
        views.map(WebKitGeometry::heightOf)
    }

    suspend fun presses(across: Double): Long = MainThread.run {
        while (System.currentTimeMillis() <= last.get()) Thread.onSpinWait()
        val application = WebKit.application()
        val time = START + number.incrementAndGet()
        val event = ObjectiveC.ask(
            WebKit.type("NSEvent"),
            "mouseEventWithType:location:modifierFlags:timestamp:windowNumber:context:eventNumber:clickCount:pressure:",
            1L,
            across,
            HALF,
            0L,
            time,
            ObjectiveC.number(window, "windowNumber"),
            MemorySegment.NULL,
            number.get(),
            1L,
            0.0,
        )
        ObjectiveC.tell(application, "postEvent:atStart:", event, WebKit.flag(true))
        val _ = ObjectiveC.ask(
            application,
            "nextEventMatchingMask:untilDate:inMode:dequeue:",
            2L,
            ObjectiveC.ask(WebKit.type("NSDate"), "distantPast"),
            ObjectiveC.string("kCFRunLoopDefaultMode"),
            WebKit.flag(true),
        )
        val _ = ObjectiveC.ask(content(), "hitTest:", across, HALF)
        System.currentTimeMillis().also(last::set)
    }

    suspend fun releases(): AtomicInteger = MainThread.run {
        val released = AtomicInteger()
        listening.set(released)
        val view = ObjectiveC.autoreleased(ObjectiveC.ask(ObjectiveC.ask(listener, "alloc"), "init"))
        ObjectiveC.tell(window, "setContentView:", view)
        released
    }

    suspend fun letGo() {
        MainThread.run {
            val typed = ObjectiveC.string("k")
            val event = ObjectiveC.ask(
                WebKit.type("NSEvent"),
                "keyEventWithType:location:modifierFlags:timestamp:windowNumber:context:characters:" +
                    "charactersIgnoringModifiers:isARepeat:keyCode:",
                RELEASED,
                0.0,
                0.0,
                0L,
                START,
                ObjectiveC.number(window, "windowNumber"),
                MemorySegment.NULL,
                typed,
                typed,
                WebKit.flag(false),
                K,
            )
            ObjectiveC.tell(ObjectiveC.ask(window, "firstResponder"), RELEASE, event)
        }
    }

    suspend fun close() {
        MainThread.run { ObjectiveC.release(window) }
    }

    private fun content(): MemorySegment = ObjectiveC.ask(window, "contentView")

    companion object {
        const val LEFT: Double = 50.0
        const val RIGHT: Double = 300.0

        private const val SIDE: Double = 400.0
        private const val HALF: Double = 200.0
        private const val START: Double = 1_000.0
        private const val RELEASED: Long = 11L
        private const val K: Long = 40L
        private const val RELEASE: String = "keyUp:"

        private val listening = AtomicReference<AtomicInteger?>()

        private val listener: MemorySegment by lazy {
            val parameters = List(3) { ValueLayout.ADDRESS }
            val function = Foreign.callback(parameters) { _ -> listening.get()?.incrementAndGet() }
            val method = ObjectiveMethod(message = RELEASE, types = "v@:@", function = function)
            ObjectiveC.extend(name = "KiroTestContent", parent = WebKit.type("NSView"), methods = listOf(method))
        }

        suspend fun open(): MacWindow = MainThread.run {
            val made = ObjectiveC.ask(WebKit.type("NSWindow"), "alloc")
            val create = "initWithContentRect:styleMask:backing:defer:"
            val window = ObjectiveC.ask(made, create, 0.0, 0.0, SIDE, SIDE, 0L, 2L, WebKit.flag(true))
            ObjectiveC.tell(window, "setReleasedWhenClosed:", WebKit.flag(false))
            MacWindow(window)
        }
    }
}
