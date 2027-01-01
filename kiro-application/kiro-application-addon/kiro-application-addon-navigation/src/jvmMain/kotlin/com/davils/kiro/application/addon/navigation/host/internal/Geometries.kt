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

package com.davils.kiro.application.addon.navigation.host.internal

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpRect
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import androidx.compose.ui.unit.width
import androidx.compose.ui.window.WindowPlacement
import com.davils.kiro.application.addon.navigation.Limits
import com.davils.kiro.application.addon.navigation.window.WindowGeometry
import com.davils.kiro.application.addon.navigation.window.WindowHandle
import com.davils.kiro.application.addon.navigation.window.WindowMemory
import com.davils.kiro.application.addon.navigation.window.WindowMode
import com.davils.kiro.application.addon.navigation.window.WindowRescue
import com.davils.kiro.application.addon.navigation.window.WindowRouter
import com.davils.kiro.application.addon.navigation.workspace.part
import com.davils.kiro.ui.window.ChromeWindowState
import com.davils.kiro.ui.window.WindowLayout
import com.davils.kiro.ui.window.chromeWindowStateOf
import com.davils.kiro.ui.window.screen.Screen
import com.davils.kiro.ui.window.screen.ScreenApi
import com.davils.kiro.ui.window.screen.ScreenRescue
import com.davils.kiro.ui.window.screen.isReachable
import kotlin.math.roundToInt

private val POSITIONS: IntRange = -Limits.MAX_WINDOW_EXTENT..Limits.MAX_WINDOW_EXTENT

private val SIZES: IntRange = 1..Limits.MAX_WINDOW_EXTENT

@Composable
internal fun restoredStateOf(window: WindowHandle, screens: ScreenApi, minimumVisible: DpSize): ChromeWindowState? =
    remember(window) {
        window.geometry.value?.takeUnless { window.isSizeOnly }?.let { geometry ->
            restoredStateOf(
                window = window,
                layout = layoutOf(geometry),
                screens = screens.screens(),
                minimumVisible = minimumVisible,
            )
        }
    }

private fun restoredStateOf(
    window: WindowHandle,
    layout: WindowLayout,
    screens: List<Screen>,
    minimumVisible: DpSize,
): ChromeWindowState? {
    val isWithinReach = isReachable(bounds = layout.bounds, screens = screens, minimumVisible = minimumVisible)
    val rescue = rescueOf(window = window, bounds = layout.bounds, screens = screens)
    if (!isWithinReach && rescue == null) return null
    return chromeWindowStateOf(
        layout = layout,
        screens = screens,
        minimumVisible = minimumVisible,
        rescue = rescue ?: ScreenRescue.Center,
        isFitted = window.kind.isFitted,
    )
}

internal val WindowHandle.isSizeOnly: Boolean get() = part == null && kind.memory == WindowMemory.Size

private fun rescueOf(window: WindowHandle, bounds: DpRect, screens: List<Screen>): ScreenRescue? {
    if (window.part == null) return rescueOf(window.kind.rescue)
    val isOnScreen = screens.any { screen -> screen.bounds.overlaps(bounds) }
    return ScreenRescue.Nearest.takeIf { isOnScreen }
}

private fun DpRect.overlaps(other: DpRect): Boolean =
    left < other.right && other.left < right && top < other.bottom && other.top < bottom

private fun rescueOf(rescue: WindowRescue): ScreenRescue? = when (rescue) {
    WindowRescue.Center -> ScreenRescue.Center
    WindowRescue.Nearest -> ScreenRescue.Nearest
    WindowRescue.Origin -> null
}

@Composable
internal fun GeometryReport(windows: WindowRouter, window: WindowHandle, chrome: ChromeWindowState) {
    LaunchedEffect(windows, window, chrome) {
        snapshotFlow { geometryOf(chrome.layout) }.collect { geometry ->
            geometry?.let { found -> val _ = windows.reportGeometry(window = window, geometry = found) }
        }
    }
}

internal fun geometryOf(layout: WindowLayout): WindowGeometry? {
    val bounds = layout.bounds
    val numbers = listOf(bounds.left, bounds.top, bounds.width, bounds.height)
    if (numbers.any { number -> !number.value.isFinite() }) return null
    return WindowGeometry(
        x = bounds.left.whole(POSITIONS),
        y = bounds.top.whole(POSITIONS),
        width = bounds.width.whole(SIZES),
        height = bounds.height.whole(SIZES),
        mode = modeOf(layout.placement),
    )
}

internal fun layoutOf(geometry: WindowGeometry): WindowLayout {
    val left = geometry.x.dp
    val top = geometry.y.dp
    val bounds = DpRect(left = left, top = top, right = left + geometry.width.dp, bottom = top + geometry.height.dp)
    return WindowLayout(bounds = bounds, placement = placementOf(geometry.mode))
}

private fun Dp.whole(range: IntRange): Int = value.roundToInt().coerceIn(range)

private fun modeOf(placement: WindowPlacement): WindowMode = when (placement) {
    WindowPlacement.Floating -> WindowMode.Floating
    WindowPlacement.Maximized -> WindowMode.Maximized
    WindowPlacement.Fullscreen -> WindowMode.Fullscreen
}

private fun placementOf(mode: WindowMode): WindowPlacement = when (mode) {
    WindowMode.Floating -> WindowPlacement.Floating
    WindowMode.Maximized -> WindowPlacement.Maximized
    WindowMode.Fullscreen -> WindowPlacement.Fullscreen
}
