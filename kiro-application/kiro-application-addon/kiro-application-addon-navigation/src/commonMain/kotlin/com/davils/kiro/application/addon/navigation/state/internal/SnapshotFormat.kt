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
import com.davils.kore.core.outcome.Outcome
import com.davils.kore.core.outcome.getOrNull

internal object SnapshotFormat {
    private const val MAGIC: String = "kiro-navigation "
    private const val HEADER: String = MAGIC + NavigationSnapshot.VERSION
    private const val FOCUS: String = "focus "
    private const val WINDOW: String = "window "
    private const val LINK: String = "link "
    private const val NEWLINE: Char = '\n'
    private const val MAX_FOCUS_DIGITS: Int = 2
    private const val FIRST_PRINTABLE: Char = ' '
    private const val LAST_PRINTABLE: Char = '~'

    fun write(snapshot: NavigationSnapshot): String {
        val lines = listOf(HEADER, FOCUS + snapshot.focus) +
            snapshot.windows.flatMap { window ->
                listOf(WINDOW + window.kind) + window.links.map { link -> LINK + link.text }
            }
        return lines.joinToString(separator = NEWLINE.toString())
    }

    fun read(text: String): Outcome<NavigationSnapshot, SnapshotRefusal> {
        val lines = text.split(NEWLINE)
        val focus = focusOf(lines.getOrNull(1))
        val refusal = framingRefusalOf(text) ?: SnapshotRefusal.Malformed.takeIf { focus == null }
        return refusal?.let { found -> Outcome.Failure(found) } ?: windowsOf(lines.drop(2)).flatMapFocus(focus ?: 0)
    }

    private fun Outcome<List<WindowSnapshot>, SnapshotRefusal>.flatMapFocus(
        focus: Int,
    ): Outcome<NavigationSnapshot, SnapshotRefusal> = when (this) {
        is Outcome.Failure -> this
        is Outcome.Success -> snapshotOf(windows = value, focus = focus)
    }

    private fun snapshotOf(windows: List<WindowSnapshot>, focus: Int): Outcome<NavigationSnapshot, SnapshotRefusal> {
        val isEmptyFocus = focus == 0 && windows.isEmpty()
        val isFocusValid = focus < windows.size || isEmptyFocus
        return when (isFocusValid) {
            true -> Outcome.Success(NavigationSnapshot(windows = windows, focus = focus))
            false -> Outcome.Failure(SnapshotRefusal.InvalidFocus)
        }
    }

    private fun framingRefusalOf(text: String): SnapshotRefusal? {
        val isPrintable = text.all { character -> character == NEWLINE || character in FIRST_PRINTABLE..LAST_PRINTABLE }
        val header = text.substringBefore(NEWLINE)
        return SnapshotRefusal.TooLarge.takeIf { text.length > Limits.MAX_SNAPSHOT_BYTES }
            ?: SnapshotRefusal.Malformed.takeUnless { isPrintable }
            ?: SnapshotRefusal.UnsupportedVersion.takeIf { header != HEADER && header.startsWith(MAGIC) }
            ?: SnapshotRefusal.Malformed.takeIf { header != HEADER }
    }

    private fun focusOf(line: String?): Int? {
        val digits = line?.run { removePrefix(FOCUS).takeIf { found -> found != line } }
        val isNumber = digits != null && digits.length in 1..MAX_FOCUS_DIGITS && digits.all(Char::isDigit)
        return digits?.toIntOrNull()?.takeIf { isNumber }
    }

    private fun windowsOf(lines: List<String>): Outcome<List<WindowSnapshot>, SnapshotRefusal> {
        val isFramed = lines.firstOrNull()?.startsWith(WINDOW) ?: true
        val starts = lines.indices.filter { index -> lines[index].startsWith(WINDOW) }
        val ends = starts.drop(1) + lines.size
        val blocks = starts.zip(ends) { start, end -> lines.subList(fromIndex = start, toIndex = end) }
        val refusal = SnapshotRefusal.Malformed.takeUnless { isFramed }
            ?: SnapshotRefusal.TooManyWindows.takeIf { blocks.size > Limits.MAX_WINDOWS }
        if (refusal != null) return Outcome.Failure(refusal)
        val windows = blocks.map { block -> windowOf(block) }
        val failure = windows.firstNotNullOfOrNull { window -> window as? Outcome.Failure }
        return failure ?: Outcome.Success(windows.mapNotNull { window -> window.getOrNull() })
    }

    private fun windowOf(block: List<String>): Outcome<WindowSnapshot, SnapshotRefusal> {
        val kind = block.first().removePrefix(WINDOW)
        val lines = block.drop(1)
        val areLinks = lines.isNotEmpty() && lines.all { line -> line.startsWith(LINK) }
        val links = lines.map { line -> canonicalOf(line.removePrefix(LINK)) }
        val refusal = SnapshotRefusal.InvalidKind.takeUnless { Names.DESTINATION.matches(kind) }
            ?: SnapshotRefusal.Malformed.takeUnless { areLinks }
            ?: SnapshotRefusal.TooManyLinks.takeIf { links.size > Limits.MAX_STACK_DEPTH }
            ?: SnapshotRefusal.InvalidLink.takeIf { links.any { link -> link == null } }
        return refusal?.let { found -> Outcome.Failure(found) }
            ?: Outcome.Success(WindowSnapshot(kind = kind, links = links.filterNotNull()))
    }

    private fun canonicalOf(text: String): RouteLink? {
        val link = RouteLink.parse(text).getOrNull()
        return link?.takeIf { found -> found.text == text }
    }
}
