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

package com.davils.kiro.ui.window.screen

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.DpRect
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.coerceIn
import androidx.compose.ui.unit.height
import androidx.compose.ui.unit.isSpecified
import androidx.compose.ui.unit.size
import androidx.compose.ui.unit.width
import androidx.compose.ui.window.WindowPosition

/**
 * Returns where a window opens again: at [saved] if enough of it is still visible on the work area of a screen, or
 * centered on the primary screen in the size [fallback] if its screen is gone or it would only show a sliver.
 *
 * Use it to restore the bounds of a window that an application remembered, so that a window never opens on a screen
 * that is no longer attached.
 *
 * @param saved the bounds the window had when it was remembered.
 * @param screens the screens attached now, such as the ones of [ScreenApi.System].
 * @param fallback the size of the window when it has to move to the primary screen.
 * @param minimumVisible the size of [saved] that must lie on a work area for the window to stay where it was.
 * @return the bounds the window opens in.
 * @since 1.0.0
 */
public fun visibleBoundsOf(saved: DpRect, screens: List<Screen>, fallback: DpSize, minimumVisible: DpSize): DpRect {
    val primary = screens.firstOrNull { screen -> screen.isPrimary }
    if (primary == null || isVisibleOnAny(bounds = saved, screens = screens, minimum = minimumVisible)) return saved
    return centeredOn(area = primary.workArea, size = fallback)
}

/**
 * Returns whether at least [minimumVisible] of [bounds] lies on the work area of one of [screens], or no screen is
 * known.
 *
 * @param bounds the bounds a window had when it was remembered.
 * @param screens the screens attached now, such as the ones of [ScreenApi.System].
 * @param minimumVisible the size of [bounds] that must lie on a work area.
 * @return whether a window opens there within reach.
 * @since 1.0.0
 */
public fun isReachable(bounds: DpRect, screens: List<Screen>, minimumVisible: DpSize): Boolean =
    screens.isEmpty() || isVisibleOnAny(bounds = bounds, screens = screens, minimum = minimumVisible)

/**
 * Returns where a remembered window opens again on the screens attached now.
 *
 * A window within reach keeps its place. One out of reach goes where [rescue] says. With [isFitted], a window larger
 * than the work area of its screen shrinks to it, such as after a change to a lower resolution.
 *
 * @param saved the bounds the window had when it was remembered.
 * @param screens the screens attached now, such as the ones of [ScreenApi.System].
 * @param minimumVisible the size of [saved] that must lie on a work area for the window to stay where it was.
 * @param rescue where the window goes when its place is out of reach.
 * @param isFitted whether the window shrinks to the work area of its screen.
 * @return the bounds the window opens in.
 * @since 1.0.0
 */
public fun reachableBoundsOf(
    saved: DpRect,
    screens: List<Screen>,
    minimumVisible: DpSize,
    rescue: ScreenRescue = ScreenRescue.Center,
    isFitted: Boolean = true,
): DpRect {
    val isWithinReach = isReachable(bounds = saved, screens = screens, minimumVisible = minimumVisible)
    val isCentered = !isWithinReach && rescue == ScreenRescue.Center
    val nearest = screens.minByOrNull { screen -> distanceOf(from = middleOf(saved), area = screen.bounds) }
    val screen = screens.firstOrNull { found -> found.isPrimary && isCentered } ?: nearest
    val area = screen?.workArea ?: saved
    val fitted = fittedSizeOf(size = saved.size, area = area).takeIf { isFitted } ?: saved.size
    if (isWithinReach && fitted == saved.size) return saved
    val place = DpOffset(x = saved.left, y = saved.top)
    val origin = middleOriginOf(area = area, size = fitted).takeIf { isCentered } ?: place
    return DpRect(origin = originWithin(area = area, origin = origin, size = fitted), size = fitted)
}

internal fun positionOver(parent: DpRect?, size: DpSize, screens: List<Screen>): WindowPosition? {
    val isSized = size.width.isSpecified && size.height.isSpecified
    if (parent == null || !isSized) return null
    val middle = middleOf(parent)
    val origin = middleOriginOf(area = parent, size = size)
    val area = screens.firstOrNull { screen -> middle in screen.bounds }?.workArea
    val shown = area?.let { found -> originWithin(area = found, origin = origin, size = size) } ?: origin
    return WindowPosition(x = shown.x, y = shown.y)
}

internal fun screenOf(bounds: DpRect?, screens: List<Screen>): Screen? {
    val middle = bounds?.let(::middleOf)
    val found = screens.firstOrNull { screen -> middle != null && middle in screen.bounds }
    return found ?: screens.firstOrNull { screen -> screen.isPrimary } ?: screens.firstOrNull()
}

private fun middleOf(area: DpRect): DpOffset =
    DpOffset(x = (area.left + area.right) / 2, y = (area.top + area.bottom) / 2)

private fun middleOriginOf(area: DpRect, size: DpSize): DpOffset {
    val middle = middleOf(area)
    return DpOffset(x = middle.x - size.width / 2, y = middle.y - size.height / 2)
}

private fun originWithin(area: DpRect, origin: DpOffset, size: DpSize): DpOffset = DpOffset(
    x = origin.x.within(start = area.left, end = area.right - size.width),
    y = origin.y.within(start = area.top, end = area.bottom - size.height),
)

internal fun fittedSizeOf(size: DpSize, area: DpRect): DpSize = DpSize(
    width = minOf(a = size.width, b = area.width),
    height = minOf(a = size.height, b = area.height),
)

private fun distanceOf(from: DpOffset, area: DpRect): Float {
    val x = from.x - from.x.within(start = area.left, end = area.right)
    val y = from.y - from.y.within(start = area.top, end = area.bottom)
    return x.value * x.value + y.value * y.value
}

private operator fun DpRect.contains(point: DpOffset): Boolean =
    point.x >= left && point.x < right && point.y >= top && point.y < bottom

private fun Dp.within(start: Dp, end: Dp): Dp = coerceIn(minimumValue = start, maximumValue = maxOf(a = start, b = end))

internal fun isVisibleOnAny(bounds: DpRect, screens: List<Screen>, minimum: DpSize): Boolean =
    screens.any { screen -> isVisibleOn(bounds = bounds, area = screen.workArea, minimum = minimum) }

internal fun workAreaOf(screen: DpRect, insets: ScreenInsets): DpRect = DpRect(
    left = screen.left + insets.left,
    top = screen.top + insets.top,
    right = screen.right - insets.right,
    bottom = screen.bottom - insets.bottom,
)

internal fun centeredOn(area: DpRect, size: DpSize): DpRect {
    val width = minOf(a = size.width, b = area.width)
    val height = minOf(a = size.height, b = area.height)
    val origin = DpOffset(x = area.left + (area.width - width) / 2, y = area.top + (area.height - height) / 2)
    return DpRect(origin = origin, size = DpSize(width = width, height = height))
}

private fun isVisibleOn(bounds: DpRect, area: DpRect, minimum: DpSize): Boolean {
    val width = minOf(a = bounds.right, b = area.right) - maxOf(a = bounds.left, b = area.left)
    val height = minOf(a = bounds.bottom, b = area.bottom) - maxOf(a = bounds.top, b = area.top)
    val isWide = width >= minOf(a = minimum.width, b = bounds.width)
    val isHigh = height >= minOf(a = minimum.height, b = bounds.height)
    return isWide && isHigh
}
