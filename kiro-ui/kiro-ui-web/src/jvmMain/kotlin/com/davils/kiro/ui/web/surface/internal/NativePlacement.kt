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

package com.davils.kiro.ui.web.surface.internal

import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.unit.toSize
import com.davils.kiro.platform.web.view.NativeView
import com.davils.kiro.platform.web.view.ViewBounds

internal class NativePlacement(private val view: NativeView, private val window: PageWindow) {
    private var bounds: Rect = Rect.Zero
    private var clip: Rect = Rect.Zero

    val requester: FocusRequester = FocusRequester()

    var hasPage: Boolean = true
        set(value) {
            val isNew = value && !field
            field = value
            if (isNew) place()
        }

    var isHidden: Boolean = false
        set(value) {
            val isChanged = field != value
            field = value
            if (isChanged) place()
        }

    fun attach(isLayered: Boolean) {
        val handle = window.handle ?: return
        view.attach(window = handle, isBelow = isLayered)
        place()
    }

    fun move(coordinates: LayoutCoordinates) {
        move(
            bounds = Rect(offset = coordinates.positionInWindow(), size = coordinates.size.toSize()),
            clip = coordinates.boundsInWindow(),
        )
    }

    fun move(bounds: Rect, clip: Rect) {
        this.bounds = bounds
        this.clip = clip
        place()
    }

    private fun place() {
        if (!hasPage) return
        val shown = clip.takeUnless { isHidden } ?: Rect(offset = clip.topLeft, size = Rect.Zero.size)
        view.place(bounds = boundsOf(bounds), clip = boundsOf(shown))
    }

    private fun boundsOf(rect: Rect): ViewBounds {
        val scale = window.scale
        return ViewBounds(
            left = window.left + rect.left / scale,
            top = window.top + rect.top / scale,
            width = rect.width / scale,
            height = rect.height / scale,
        )
    }
}
