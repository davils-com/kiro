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

package com.davils.kiro.application.addon.navigation.state.internal

import com.davils.kiro.application.addon.navigation.Limits
import com.davils.kiro.application.addon.navigation.internal.Names
import com.davils.kiro.application.addon.navigation.route.RouteLink
import com.davils.kiro.application.addon.navigation.state.NavigationSnapshot
import com.davils.kiro.application.addon.navigation.state.SnapshotRefusal
import com.davils.kiro.application.addon.navigation.state.WindowSnapshot
import com.davils.kiro.application.addon.navigation.window.WindowGeometry
import com.davils.kiro.application.addon.navigation.window.WindowMode
import com.davils.kore.core.outcome.Outcome
import com.davils.kore.core.outcome.failureOrNull
import com.davils.kore.core.outcome.getOrNull

internal object SnapshotFormat {
    private const val MAGIC: String = "kiro-navigation "
    private const val FIRST_VERSION: Int = 1
    private const val PLACES_VERSION: Int = 3
    private const val FOCUS: String = "focus "
    private const val WINDOW: String = "window "
    private const val PLACE: String = "place "
    private const val GEOMETRY: String = "geometry "
    private const val LINK: String = "link "
    private const val NEWLINE: Char = '\n'
    private const val SPACE: Char = ' '
    private const val MAX_FOCUS_DIGITS: Int = 2
    private const val GEOMETRY_NUMBERS: Int = 4
    private const val FIRST_PRINTABLE: Char = ' '
    private const val LAST_PRINTABLE: Char = '~'
    private val VERSIONS: IntRange = FIRST_VERSION..NavigationSnapshot.VERSION
    private val POSITIONS: IntRange = -Limits.MAX_WINDOW_EXTENT..Limits.MAX_WINDOW_EXTENT
    private val SIZES: IntRange = 1..Limits.MAX_WINDOW_EXTENT
    private val MODES: Map<String, WindowMode> = WindowMode.entries.associateBy { mode -> mode.name.lowercase() }

    fun write(snapshot: NavigationSnapshot): String {
        val lines = listOf(MAGIC + NavigationSnapshot.VERSION, FOCUS + snapshot.focus) +
            snapshot.places.map { (kind, geometry) -> PLACE + kind + SPACE + numbersOf(geometry) } +
            snapshot.windows.flatMap { window ->
                listOf(WINDOW + window.kind) +
                    listOfNotNull(window.geometry?.let(::geometryLineOf)) +
                    window.links.map { link -> LINK + link.text }
            }
        return lines.joinToString(separator = NEWLINE.toString())
    }

    fun read(text: String): Outcome<NavigationSnapshot, SnapshotRefusal> {
        val isTooLarge = text.length > Limits.MAX_SNAPSHOT_BYTES
        return Outcome.Failure(SnapshotRefusal.TooLarge).takeIf { isTooLarge } ?: bounded(text)
    }

    private fun bounded(text: String): Outcome<NavigationSnapshot, SnapshotRefusal> {
        val lines = text.split(NEWLINE)
        val focus = focusOf(lines.getOrNull(1))
        val version = versionOf(text.substringBefore(NEWLINE))
        val refusal = framingRefusalOf(text = text, version = version)
            ?: SnapshotRefusal.Malformed.takeIf { focus == null }
        if (refusal != null) return Outcome.Failure(refusal)
        return framed(lines = lines.drop(2), focus = focus ?: 0, version = version ?: FIRST_VERSION)
    }

    private fun framed(lines: List<String>, focus: Int, version: Int): Outcome<NavigationSnapshot, SnapshotRefusal> {
        val placeLines = lines.takeWhile { line -> line.startsWith(PLACE) }
        val places = PlaceFormat.read(
            lines = placeLines.map { line -> line.removePrefix(PLACE) },
            geometry = ::geometryOf,
        )
        val refusal = SnapshotRefusal.Malformed.takeIf { placeLines.isNotEmpty() && version < PLACES_VERSION }
            ?: places.failureOrNull()
        if (refusal != null) return Outcome.Failure(refusal)
        val windows = windowsOf(lines = lines.drop(placeLines.size), hasGeometry = version > FIRST_VERSION)
        return windows.flatMapFocus(focus = focus, places = places.getOrNull().orEmpty())
    }

    private fun geometryLineOf(geometry: WindowGeometry): String = GEOMETRY + numbersOf(geometry)

    private fun numbersOf(geometry: WindowGeometry): String {
        val numbers = listOf(geometry.x, geometry.y, geometry.width, geometry.height)
        return geometry.mode.name.lowercase() + SPACE + numbers.joinToString(separator = SPACE.toString())
    }

    private fun Outcome<List<WindowSnapshot>, SnapshotRefusal>.flatMapFocus(
        focus: Int,
        places: Map<String, WindowGeometry>,
    ): Outcome<NavigationSnapshot, SnapshotRefusal> = when (this) {
        is Outcome.Failure -> this
        is Outcome.Success -> snapshotOf(windows = value, focus = focus, places = places)
    }

    private fun snapshotOf(
        windows: List<WindowSnapshot>,
        focus: Int,
        places: Map<String, WindowGeometry>,
    ): Outcome<NavigationSnapshot, SnapshotRefusal> {
        val isEmptyFocus = focus == 0 && windows.isEmpty()
        val isFocusValid = focus < windows.size || isEmptyFocus
        return when (isFocusValid) {
            true -> Outcome.Success(NavigationSnapshot(windows = windows, focus = focus, places = places))
            false -> Outcome.Failure(SnapshotRefusal.InvalidFocus)
        }
    }

    private fun versionOf(header: String): Int? {
        val digits = header.removePrefix(MAGIC).takeIf { found -> found != header }
        return VERSIONS.firstOrNull { version -> version.toString() == digits }
    }

    private fun framingRefusalOf(text: String, version: Int?): SnapshotRefusal? {
        val isPrintable = text.all { character -> character == NEWLINE || character in FIRST_PRINTABLE..LAST_PRINTABLE }
        val header = text.substringBefore(NEWLINE)
        return SnapshotRefusal.Malformed.takeUnless { isPrintable }
            ?: SnapshotRefusal.UnsupportedVersion.takeIf { version == null && header.startsWith(MAGIC) }
            ?: SnapshotRefusal.Malformed.takeIf { version == null }
    }

    private fun focusOf(line: String?): Int? {
        val digits = line?.run { removePrefix(FOCUS).takeIf { found -> found != line } }
        val isNumber = digits != null && digits.length in 1..MAX_FOCUS_DIGITS && digits.all(Char::isDigit)
        return digits?.toIntOrNull()?.takeIf { isNumber }
    }

    private fun windowsOf(lines: List<String>, hasGeometry: Boolean): Outcome<List<WindowSnapshot>, SnapshotRefusal> {
        val isFramed = lines.firstOrNull()?.startsWith(WINDOW) ?: true
        val starts = lines.indices.filter { index -> lines[index].startsWith(WINDOW) }
        val ends = starts.drop(1) + lines.size
        val blocks = starts.zip(ends) { start, end -> lines.subList(fromIndex = start, toIndex = end) }
        val refusal = SnapshotRefusal.Malformed.takeUnless { isFramed }
            ?: SnapshotRefusal.TooManyWindows.takeIf { blocks.size > Limits.MAX_WINDOWS }
        if (refusal != null) return Outcome.Failure(refusal)
        val windows = blocks.map { block -> windowOf(block = block, hasGeometry = hasGeometry) }
        val failure = windows.firstNotNullOfOrNull { window -> window as? Outcome.Failure }
        return failure ?: Outcome.Success(windows.mapNotNull { window -> window.getOrNull() })
    }

    private fun windowOf(block: List<String>, hasGeometry: Boolean): Outcome<WindowSnapshot, SnapshotRefusal> {
        val kind = block.first().removePrefix(WINDOW)
        val geometryLine = block.getOrNull(1)?.takeIf { line -> line.startsWith(GEOMETRY) }
        val lines = block.drop(1 + listOfNotNull(geometryLine).size)
        val geometry = geometryLine?.let { line -> geometryOf(line.removePrefix(GEOMETRY)) }
        val areLinks = lines.isNotEmpty() && lines.all { line -> line.startsWith(LINK) }
        val links = lines.map { line -> canonicalOf(line.removePrefix(LINK)) }
        val refusal = SnapshotRefusal.InvalidKind.takeUnless { Names.DESTINATION.matches(kind) }
            ?: SnapshotRefusal.Malformed.takeUnless { areLinks }
            ?: SnapshotRefusal.Malformed.takeIf { geometryLine != null && !hasGeometry }
            ?: SnapshotRefusal.InvalidGeometry.takeIf { geometryLine != null && geometry == null }
            ?: SnapshotRefusal.TooManyLinks.takeIf { links.size > Limits.MAX_STACK_DEPTH }
            ?: SnapshotRefusal.InvalidLink.takeIf { links.any { link -> link == null } }
        return refusal?.let { found -> Outcome.Failure(found) }
            ?: Outcome.Success(WindowSnapshot(kind = kind, links = links.filterNotNull(), geometry = geometry))
    }

    private fun geometryOf(text: String): WindowGeometry? {
        val parts = text.split(SPACE)
        val mode = MODES[parts.first()]
        val numbers = parts.drop(1).map(::canonicalNumberOf)
        val isComplete = numbers.size == GEOMETRY_NUMBERS && numbers.all { number -> number != null }
        if (mode == null || !isComplete) return null
        return geometryOf(values = numbers.filterNotNull(), mode = mode)
    }

    private fun geometryOf(values: List<Int>, mode: WindowMode): WindowGeometry? {
        val (x, y, width, height) = values
        val isInRange = x in POSITIONS && y in POSITIONS && width in SIZES && height in SIZES
        if (!isInRange) return null
        return WindowGeometry(x = x, y = y, width = width, height = height, mode = mode)
    }

    private fun canonicalNumberOf(text: String): Int? {
        val number = text.toIntOrNull()
        return number?.takeIf { found -> found.toString() == text }
    }

    private fun canonicalOf(text: String): RouteLink? {
        val link = RouteLink.parse(text).getOrNull()
        return link?.takeIf { found -> found.text == text }
    }
}
