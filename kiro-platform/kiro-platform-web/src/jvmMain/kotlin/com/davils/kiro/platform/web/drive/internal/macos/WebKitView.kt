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
import com.davils.kiro.platform.foreign.releaseAll
import com.davils.kiro.platform.web.view.NativeView
import com.davils.kiro.platform.web.view.ViewBounds
import com.davils.kiro.platform.web.view.ViewCommand
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.annotation.DavilsPlatformBinding
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import java.lang.foreign.MemorySegment
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicReference

@DavilsPlatformBinding
internal class WebKitView(
    private val web: MemorySegment,
    private val container: MemorySegment,
    private val observer: MemorySegment,
) : NativeView {
    private val focused = MutableStateFlow(false)
    private val left = MutableSharedFlow<Boolean>(extraBufferCapacity = 1)
    private val wanted = AtomicReference<Pair<ViewBounds, ViewBounds>?>()
    private val isSettling = AtomicBoolean()
    private var watched: MemorySegment = MemorySegment.NULL
    private var isClosed: Boolean = false

    override val focus: StateFlow<Boolean> = focused.asStateFlow()

    override val exits: SharedFlow<Boolean> = left.asSharedFlow()

    init {
        WebKitContainer.onLeave(container) { isBackward -> val _ = left.tryEmit(isBackward) }
    }

    override fun attach(window: Long, isBelow: Boolean) {
        whileOpen {
            leave()
            watch(MemorySegment.ofAddress(window))
            val content = ObjectiveC.ask(watched, "contentView")
            ObjectiveC.tell(container, "addSubview:", web)
            ObjectiveC.tell(content, "addSubview:", container)
            ObjectiveC.tell(ObjectiveC.ask(container, "layer"), "setZPosition:", BEHIND.takeIf { isBelow } ?: 0.0)
            WebKitTree.join(window = watched, web = web)
            ObjectiveC.tell(container, FOLLOWS, web)
            ObjectiveC.tell(web, FOLLOWS, container)
            settle()
        }
    }

    override fun place(bounds: ViewBounds, clip: ViewBounds) {
        wanted.set(bounds to clip)
        if (isSettling.compareAndSet(false, true)) whileOpen(::settle)
    }

    override fun reach(isOpen: Boolean) {
        WebKitContainer.reach(container = container, isOpen = isOpen)
    }

    override fun replay(at: Long) {
        whileOpen { WebKitContainer.replay(container = container, at = at) }
    }

    override fun edit(command: ViewCommand) {
        whileOpen { WebKitContainer.edit(container = container, command = command) }
    }

    override fun focus(isFocused: Boolean) {
        whileOpen {
            val window = ObjectiveC.ask(container, "window")
            val target = web.takeIf { isFocused } ?: ObjectiveC.ask(window, "contentView")
            if (!ObjectiveC.isNil(window)) {
                val _ = ObjectiveC.flag(window, "makeFirstResponder:", target)
            }
            look()
        }
    }

    override fun detach() {
        whileOpen(::leave)
    }

    fun close() {
        isClosed = true
        releaseAll(
            ::leave,
            { ObjectiveC.tell(web, LEAVE) },
            { WebKitContainer.dispose(container) },
            { ObjectiveC.release(web) },
        )
    }

    fun look() {
        val window = ObjectiveC.ask(container, "window")
        val responder = window.takeUnless(ObjectiveC::isNil)?.let { shown -> ObjectiveC.ask(shown, "firstResponder") }
        val isView = responder != null && ObjectiveC.flag(responder, "isKindOfClass:", WebKit.type("NSView"))
        focused.value = isView && ObjectiveC.flag(responder, "isDescendantOf:", web)
    }

    private fun whileOpen(action: () -> Unit) {
        MainThread.insist { if (!isClosed) action() }
    }

    private fun settle() {
        isSettling.set(false)
        val content = ObjectiveC.ask(container, "superview")
        val [bounds, clip] = wanted.get() ?: return
        if (!ObjectiveC.isNil(content)) move(content = content, bounds = bounds, clip = clip)
    }

    private fun leave() {
        val window = watched
        watched = MemorySegment.NULL
        reach(false)
        releaseAll({ ObjectiveC.tell(container, LEAVE) }, { unwatch(window) })
        focused.value = false
    }

    private fun unwatch(window: MemorySegment) {
        if (ObjectiveC.isNil(window)) return
        releaseAll(
            { ObjectiveC.tell(window, "removeObserver:forKeyPath:", observer, ObjectiveC.string(KEYBOARD)) },
            { ObjectiveC.release(window) },
        )
    }

    private fun watch(window: MemorySegment) {
        watched = ObjectiveC.ask(window, "retain")
        val path = ObjectiveC.string(KEYBOARD)
        ObjectiveC.tell(window, "addObserver:forKeyPath:options:context:", observer, path, 0L, MemorySegment.NULL)
    }

    private fun move(content: MemorySegment, bounds: ViewBounds, clip: ViewBounds) {
        val top = clip.top.takeIf { ObjectiveC.flag(content, "isFlipped") } ?: upwards(content, clip)
        ObjectiveC.tell(container, "setHidden:", WebKit.flag(clip.width <= 0.0 || clip.height <= 0.0))
        ObjectiveC.tell(container, "setFrameOrigin:", clip.left, top)
        ObjectiveC.tell(container, "setFrameSize:", clip.width, clip.height)
        ObjectiveC.tell(web, "setFrameOrigin:", bounds.left - clip.left, bounds.top - clip.top)
        ObjectiveC.tell(web, "setFrameSize:", bounds.width, bounds.height)
    }

    private fun upwards(content: MemorySegment, clip: ViewBounds): Double =
        WebKitGeometry.heightOf(content) - clip.top - clip.height

    companion object {
        const val KEYBOARD: String = "firstResponder"

        private const val BEHIND: Double = -1.0
        private const val LEAVE: String = "removeFromSuperview"
        private const val FOLLOWS: String = "setNextKeyView:"
    }
}
