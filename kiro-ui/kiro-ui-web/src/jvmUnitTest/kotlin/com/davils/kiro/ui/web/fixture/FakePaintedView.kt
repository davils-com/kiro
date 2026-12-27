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

package com.davils.kiro.ui.web.fixture

import com.davils.kiro.platform.web.view.PaintedView
import com.davils.kiro.platform.web.view.ViewBounds
import com.davils.kiro.platform.web.view.ViewMenu
import com.davils.kiro.platform.web.view.ViewPixels
import com.davils.kiro.platform.web.view.ViewPointer
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import java.lang.foreign.Arena
import java.lang.foreign.MemorySegment
import java.lang.foreign.ValueLayout

internal class FakePaintedView : PaintedView {
    private var isEmpty: Boolean = true
    private val memory: MemorySegment = Arena.ofAuto().allocate(SIDE * SIDE * PIXEL, PIXEL)

    override val paints: MutableStateFlow<Long> = MutableStateFlow(0L)

    override val pointer: MutableStateFlow<ViewPointer> = MutableStateFlow(ViewPointer.Arrow)

    override val writing: MutableStateFlow<ViewBounds?> = MutableStateFlow(null)

    override val menu: MutableStateFlow<ViewMenu?> = MutableStateFlow(null)

    override val exits: MutableSharedFlow<Boolean> = MutableSharedFlow(extraBufferCapacity = 1)

    override val input: FakeInput = FakeInput()

    val calls: MutableList<String> = mutableListOf()

    fun paint(color: Int) {
        isEmpty = false
        for (offset in 0 until memory.byteSize() step PIXEL) memory.set(ValueLayout.JAVA_INT, offset, color)
        paints.value += 1
    }

    fun clear() {
        isEmpty = true
        paints.value += 1
    }

    override fun read(reader: (ViewPixels) -> Unit) {
        if (isEmpty) return
        calls += "read"
        reader(
            ViewPixels(
                address = memory.address(),
                width = SIDE.toInt(),
                height = SIDE.toInt(),
                stride = (SIDE * PIXEL).toInt(),
            ),
        )
    }

    override fun resize(width: Int, height: Int, scale: Double) {
        calls += "resize $width $height $scale"
    }

    override fun show(isShown: Boolean) {
        calls += "show $isShown"
    }

    override fun choose(index: Int?) {
        calls += "choose " + (index ?: "nothing")
        menu.value = null
    }

    private companion object {
        const val SIDE: Long = 64
        const val PIXEL: Long = 4
    }
}
