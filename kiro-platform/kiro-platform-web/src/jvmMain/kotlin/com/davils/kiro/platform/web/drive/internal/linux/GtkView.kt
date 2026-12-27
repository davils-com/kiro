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

package com.davils.kiro.platform.web.drive.internal.linux

import com.davils.kiro.platform.web.drive.internal.remote.RemoteCommand
import com.davils.kiro.platform.web.drive.internal.remote.RemoteEvent
import com.davils.kiro.platform.web.drive.internal.remote.RemoteMessage
import com.davils.kiro.platform.web.drive.internal.remote.RemoteReader
import com.davils.kiro.platform.web.drive.internal.remote.RemoteView
import com.davils.kiro.platform.web.view.PaintedView
import com.davils.kiro.platform.web.view.ViewBounds
import com.davils.kiro.platform.web.view.ViewInput
import com.davils.kiro.platform.web.view.ViewMenu
import com.davils.kiro.platform.web.view.ViewOption
import com.davils.kiro.platform.web.view.ViewPixels
import com.davils.kiro.platform.web.view.ViewPointer
import com.davils.kore.core.annotation.DavilsInternal
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

internal class GtkView(private val opener: PixelOpener, private val send: (RemoteMessage) -> Unit) :
    PaintedView,
    RemoteView {
    private val lock = Any()
    private val counted = MutableStateFlow(0L)
    private val shape = MutableStateFlow(ViewPointer.Arrow)
    private val caret = MutableStateFlow<ViewBounds?>(null)
    private val offered = MutableStateFlow<ViewMenu?>(null)
    private val leaving = MutableSharedFlow<Boolean>(
        extraBufferCapacity = EXITS,
        onBufferOverflow = BufferOverflow.DROP_OLDEST,
    )
    override val handlers: Map<RemoteEvent, (RemoteReader) -> Unit> = mapOf(
        RemoteEvent.Shared to ::onShared,
        RemoteEvent.Painted to ::onPainted,
        RemoteEvent.Pointed to { reader ->
            shape.value = pointers.getOrElse(reader.byte()) { ViewPointer.Arrow }
        },
        RemoteEvent.Left to { reader -> val _ = leaving.tryEmit(reader.flag()) },
        RemoteEvent.Writing to ::onWriting,
        RemoteEvent.Menu to ::onMenu,
        RemoteEvent.MenuClosed to { offered.value = null },
    )

    private var source: PixelSource? = null
    private var pixels: ViewPixels? = null
    private var isReady: Boolean = true

    @Volatile
    private var opened: Int = 0

    @Volatile
    private var room: ViewBounds = roomOf(width = LARGEST, height = LARGEST)

    override val paints: StateFlow<Long> = counted.asStateFlow()

    override val pointer: StateFlow<ViewPointer> = shape.asStateFlow()

    override val writing: StateFlow<ViewBounds?> = caret.asStateFlow()

    override val menu: StateFlow<ViewMenu?> = offered.asStateFlow()

    override val exits: SharedFlow<Boolean> = leaving.asSharedFlow()

    override val input: ViewInput = GtkInput(send)

    override fun read(reader: (ViewPixels) -> Unit) {
        val isFirst = synchronized(lock) {
            reader(pixels ?: return)
            val isUnread = !isReady
            isReady = true
            isUnread
        }
        if (isFirst) send(RemoteMessage(RemoteCommand.Read))
    }

    override fun resize(width: Int, height: Int, scale: Double) {
        val wide = width.coerceIn(1..LARGEST)
        val high = height.coerceIn(1..LARGEST)
        room = roomOf(width = wide, height = high)
        val message = RemoteMessage(RemoteCommand.Resize).number(wide)
        send(message.number(high).decimal(scale))
    }

    override fun show(isShown: Boolean) {
        send(RemoteMessage(RemoteCommand.Show).flag(isShown))
    }

    override fun choose(index: Int?) {
        offered.value = null
        val message = RemoteMessage(RemoteCommand.Chosen).number(opened)
        send(message.number(index ?: NOTHING))
    }

    override fun clear() {
        val isGone = synchronized(lock) {
            val isSeen = pixels != null
            pixels = null
            isReady = true
            source?.close()
            source = null
            isSeen
        }
        if (isGone) counted.update { count -> count + 1 }
        shape.value = ViewPointer.Arrow
        caret.value = null
        offered.value = null
    }

    private fun onShared(reader: RemoteReader) {
        val descriptor = reader.number()
        val size = reader.wide()
        val opened = checkNotNull(opener.open(descriptor = descriptor, size = size)) { "There are no pixels to read" }
        synchronized(lock) {
            pixels = null
            source?.close()
            source = opened
        }
    }

    private fun onPainted(reader: RemoteReader) {
        val width = reader.number()
        val height = reader.number()
        val stride = reader.number()
        val isLine = width in 1..LARGEST && height in 1..LARGEST && stride >= width * PIXEL
        check(isLine) { "The picture has no such size" }
        val isWanted = width <= room.width && height <= room.height
        synchronized(lock) {
            val memory = checkNotNull(source) { "There is no memory for the picture" }
            check(stride.toLong() * height <= memory.size) { "The picture does not fit into its memory" }
            check(isReady) { "Nobody asked for another picture" }
            isReady = !isWanted
            if (isWanted) pixels = ViewPixels(address = memory.address, width = width, height = height, stride = stride)
        }
        if (isWanted) counted.update { count -> count + 1 }
        if (!isWanted) send(RemoteMessage(RemoteCommand.Read))
    }

    private fun onWriting(reader: RemoteReader) {
        val isWriting = reader.flag()
        caret.value = boundsOf(reader).takeIf { isWriting }
    }

    private fun onMenu(reader: RemoteReader) {
        opened = reader.number()
        val bounds = boundsOf(reader)
        val count = reader.number()
        check(count in 0..OPTIONS) { "The page offers $count options" }
        val menu = ViewMenu(bounds = bounds, options = List(count) { optionOf(reader) })
        val isSeen = bounds.width > 0 && bounds.height > 0
        if (isSeen) offered.value = menu
        if (!isSeen) choose(null)
    }

    private fun optionOf(reader: RemoteReader): ViewOption {
        val label = reader.text()
        val flags = reader.byte()
        return ViewOption(
            label = label,
            isEnabled = flags and ENABLED != 0,
            isSelected = flags and SELECTED != 0,
            isTitle = flags and TITLE != 0,
        )
    }

    private fun boundsOf(reader: RemoteReader): ViewBounds {
        val left = reader.number()
        val top = reader.number()
        val width = reader.number()
        val bounds = ViewBounds(
            left = left.toDouble(),
            top = top.toDouble(),
            width = width.toDouble(),
            height = reader.number().toDouble(),
        )
        return bounds.within(room)
    }

    private companion object {
        const val EXITS: Int = 8
        const val LARGEST: Int = 8_192
        const val PIXEL: Int = 4
        const val NOTHING: Int = -1
        const val OPTIONS: Int = 4_096
        const val ENABLED: Int = 1
        const val SELECTED: Int = 2
        const val TITLE: Int = 4
        val pointers: List<ViewPointer> = listOf(ViewPointer.Arrow, ViewPointer.Text, ViewPointer.Hand)

        fun roomOf(width: Int, height: Int): ViewBounds =
            ViewBounds(left = 0.0, top = 0.0, width = width.toDouble(), height = height.toDouble())
    }
}
