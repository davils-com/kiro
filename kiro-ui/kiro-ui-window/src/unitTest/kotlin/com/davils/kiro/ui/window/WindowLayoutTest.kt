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

package com.davils.kiro.ui.window

import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.DpRect
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.size
import androidx.compose.ui.window.WindowPlacement
import androidx.compose.ui.window.WindowPosition
import androidx.compose.ui.window.WindowState
import com.davils.kiro.ui.window.testing.ScreenMock
import com.davils.kore.core.annotation.DavilsInternal
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain

private val visible: DpSize = DpSize(width = 100.dp, height = 40.dp)

@OptIn(DavilsInternal::class)
class WindowLayoutTest : FunSpec({
    test("remembers the floating bounds and the placement of a window") {
        val state = ChromeWindowState(
            window = WindowState(
                position = WindowPosition(x = 10.dp, y = 20.dp),
                size = DpSize(width = 800.dp, height = 600.dp),
            ),
        )

        state.layout shouldBe WindowLayout(
            bounds = DpRect(left = 10.dp, top = 20.dp, right = 810.dp, bottom = 620.dp),
            placement = WindowPlacement.Floating,
        )
    }

    test("opens a remembered window where it was") {
        val layout = WindowLayout(
            bounds = DpRect(left = 100.dp, top = 100.dp, right = 900.dp, bottom = 700.dp),
            placement = WindowPlacement.Maximized,
        )

        val state = chromeWindowStateOf(layout = layout, screens = listOf(ScreenMock.PRIMARY), minimumVisible = visible)

        state.window.placement shouldBe WindowPlacement.Maximized
        state.window.position shouldBe WindowPosition(x = 100.dp, y = 100.dp)
        state.window.size shouldBe DpSize(width = 800.dp, height = 600.dp)
    }

    test("moves a remembered window off a screen that is gone") {
        val layout = WindowLayout(
            bounds = DpRect(left = 3000.dp, top = 100.dp, right = 3800.dp, bottom = 700.dp),
            placement = WindowPlacement.Floating,
        )

        val state = chromeWindowStateOf(layout = layout, screens = listOf(ScreenMock.PRIMARY), minimumVisible = visible)

        state.window.position shouldBe WindowPosition(x = 560.dp, y = 232.dp)
    }

    test("moves over another window, or to the middle of the screen while that has no place") {
        val size = DpSize(width = 400.dp, height = 300.dp)
        val screens = listOf(ScreenMock.PRIMARY)
        val parent = ChromeWindowState(
            window = WindowState(
                position = WindowPosition(x = 100.dp, y = 200.dp),
                size = DpSize(width = 800.dp, height = 600.dp),
            ),
        )
        val child = ChromeWindowState(window = WindowState(position = WindowPosition(x = 1.dp, y = 2.dp), size = size))

        child.centerOver(parent = parent, screens = screens)
        child.window.position shouldBe WindowPosition(x = 300.dp, y = 350.dp)
        child.window.size shouldBe size

        parent.window.isMinimized = true
        child.centerOver(parent = parent, screens = screens)
        child.window.position shouldBe WindowPosition(x = 300.dp, y = 350.dp)

        child.centerOver(parent = ChromeWindowState(window = WindowState()), screens = screens)
        child.window.position shouldBe WindowPosition(Alignment.Center)
    }

    test("gives a window its size and its placement, but not its position") {
        val layout = WindowLayout(
            bounds = DpRect(left = 3000.dp, top = 100.dp, right = 3900.dp, bottom = 700.dp),
            placement = WindowPlacement.Maximized,
        )
        val state = ChromeWindowState(window = WindowState(size = DpSize(width = 400.dp, height = 300.dp)))

        state.resizeTo(layout = layout, screens = listOf(ScreenMock.PRIMARY))

        state.window.position shouldBe WindowPosition.PlatformDefault
        state.window.placement shouldBe WindowPlacement.Maximized
        state.floatingBounds.size shouldBe DpSize(width = 900.dp, height = 600.dp)
    }

    test("shrinks a remembered size to the screen, unless it should not or no screen is known") {
        val huge = DpSize(width = 9_000.dp, height = 7_000.dp)
        val layout = WindowLayout(
            bounds = DpRect(origin = DpOffset.Zero, size = huge),
            placement = WindowPlacement.Floating,
        )
        val state = ChromeWindowState()
        val screen = ScreenMock.PRIMARY

        state.resizeTo(layout = layout, screens = listOf(screen))
        state.window.size shouldBe screen.workArea.size
        state.resizeTo(layout = layout, screens = listOf(screen), isFitted = false)
        state.window.size shouldBe huge
        state.resizeTo(layout = layout, screens = emptyList())
        state.window.size shouldBe huge
    }

    test("shrinks a remembered size to the screen the window opens on, not to the primary one") {
        val layout = WindowLayout(
            bounds = DpRect(origin = DpOffset.Zero, size = DpSize(width = 2_200.dp, height = 1_300.dp)),
            placement = WindowPlacement.Floating,
        )
        val screens = listOf(ScreenMock.PRIMARY, ScreenMock.SECONDARY)
        val beside = WindowPosition(x = 2_000.dp, y = 100.dp)
        val size = DpSize(width = 400.dp, height = 300.dp)
        val parent = ChromeWindowState(window = WindowState(position = beside, size = size))
        val child = ChromeWindowState()
        val placed = ChromeWindowState(window = WindowState(position = beside, size = size))
        val gone = WindowPosition(x = 9_000.dp, y = 0.dp)
        val lost = ChromeWindowState(window = WindowState(position = gone, size = size))

        child.resizeTo(layout = layout, screens = screens, parent = parent)
        child.window.size shouldBe layout.bounds.size
        placed.resizeTo(layout = layout, screens = screens)
        placed.window.size shouldBe layout.bounds.size
        lost.resizeTo(layout = layout, screens = screens)
        lost.window.size shouldBe ScreenMock.PRIMARY.workArea.size
        child.resizeTo(layout = layout, screens = listOf(ScreenMock.SECONDARY))
        child.window.size shouldBe layout.bounds.size
    }

    test("is a value") {
        val layout = WindowLayout(
            bounds = DpRect(left = 0.dp, top = 0.dp, right = 10.dp, bottom = 10.dp),
            placement = WindowPlacement.Floating,
        )

        layout.copy(placement = WindowPlacement.Fullscreen).placement shouldBe WindowPlacement.Fullscreen
        layout.copy() shouldBe layout
        layout.hashCode() shouldBe layout.copy().hashCode()
        layout.toString() shouldContain "placement=Floating"
    }
})
