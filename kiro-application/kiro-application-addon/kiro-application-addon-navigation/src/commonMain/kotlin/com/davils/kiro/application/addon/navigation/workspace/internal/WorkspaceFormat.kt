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

package com.davils.kiro.application.addon.navigation.workspace.internal

import com.davils.kiro.application.addon.navigation.Limits
import com.davils.kiro.application.addon.navigation.route.internal.PercentCodec
import com.davils.kiro.application.addon.navigation.state.SnapshotRefusal
import com.davils.kiro.ui.components.docking.layout.DockGroup
import com.davils.kiro.ui.components.docking.layout.DockNode
import com.davils.kiro.ui.components.docking.layout.DockPanel
import com.davils.kiro.ui.components.docking.layout.DockPlace
import com.davils.kiro.ui.components.docking.layout.DockRules
import com.davils.kiro.ui.components.docking.layout.DockSplit
import com.davils.kore.core.outcome.Outcome
import kotlin.math.roundToInt

internal object WorkspaceFormat {
    const val MAGIC: String = "kiro-workspace "
    const val VERSION: Int = 1
    const val VIEW: String = "view"
    const val LINK: String = "link"
    const val HOME: String = "home"
    const val SIZE: String = "size"
    const val PANEL: String = "panel"
    const val MAIN: String = "main"
    const val WINDOW: String = "window"
    const val SPLIT: String = "split"
    const val GROUP: String = "group"
    const val OPEN: String = "open"
    const val CLOSED: String = "closed"
    const val HIDDEN: String = "hidden"
    const val MAXIMIZED: String = "maximized"
    const val FLOATING: String = "floating"
    const val NONE: String = "-"
    const val SHARE_FACTOR: Int = 100
    val RULES: DockRules = DockRules(isToolTabbed = true, isWindowShared = true)
    private const val NEWLINE: String = "\n"
    private const val SPACE: String = " "

    fun write(snapshot: WorkspaceSnapshot): String {
        val layout = snapshot.layout
        val lines = listOf(MAGIC + VERSION) +
            snapshot.views.flatMap(::linesOf) +
            layout.homes.map { [view, edge] -> lineOf(HOME, view, nameOf(edge)) } +
            layout.edgeSizes.map { [edge, size] -> lineOf(SIZE, nameOf(edge), shareOf(size)) } +
            layout.panels.map { panel -> lineOf(PANEL, panel.view, nameOf(panel.edge), stateOf(panel)) } +
            layout.root?.let { root -> listOf(MAIN) + linesOf(root) }.orEmpty() +
            layout.windows.flatMap { window -> listOf(lineOf(window.place)) + linesOf(window.root) }
        return lines.joinToString(separator = NEWLINE)
    }

    fun read(text: String): Outcome<WorkspaceSnapshot, SnapshotRefusal> {
        val isTooLarge = text.length > Limits.MAX_WORKSPACE_LENGTH
        val header = text.substringBefore(NEWLINE)
        val refusal = SnapshotRefusal.TooLarge.takeIf { isTooLarge }
            ?: SnapshotRefusal.Malformed.takeUnless { header.startsWith(MAGIC) }
            ?: SnapshotRefusal.UnsupportedVersion.takeIf { header != MAGIC + VERSION }
        val lines = text.split(NEWLINE).drop(1)
        return refusal?.let { found -> Outcome.Failure(found) } ?: WorkspaceReader(lines).read()
    }

    fun nameOf(value: Enum<*>): String = value.name.lowercase()

    private fun stateOf(panel: DockPanel): String {
        val closed = CLOSED.takeIf { panel.isIconShown } ?: HIDDEN
        return OPEN.takeIf { panel.isOpen } ?: closed
    }

    private fun linesOf(view: ViewSnapshot): List<String> {
        val name = view.name?.let(PercentCodec::encode)
        val line = listOfNotNull(VIEW, view.id, name).joinToString(separator = SPACE)
        return listOf(line) + view.links.map { link -> lineOf(LINK, link.text) }
    }

    private fun linesOf(node: DockNode): List<String> = when (node) {
        is DockGroup -> {
            val active = node.active ?: NONE
            listOf(lineOf(listOf(GROUP, active) + node.views))
        }

        is DockSplit -> {
            val line = lineOf(listOf(SPLIT, nameOf(node.orientation)) + sharesOf(node.sizes))
            listOf(line) + node.parts.flatMap(::linesOf)
        }
    }

    private fun lineOf(place: DockPlace?): String {
        if (place == null) return WINDOW
        val numbers = listOf(place.x, place.y, place.width, place.height)
        val mode = MAXIMIZED.takeIf { place.isMaximized } ?: FLOATING
        val texts = numbers.map { number -> number?.toString() ?: NONE }
        return lineOf(listOf(WINDOW) + texts + mode)
    }

    private fun sharesOf(sizes: List<Float>): List<String> {
        val ends = sizes.runningFold(0f) { sum, size -> sum + size }
        val rounded = ends.map { end -> hundredthsOf(end) }
        return rounded.zipWithNext { start, end -> textOf(end - start) }
    }

    private fun shareOf(size: Float): String = textOf(hundredthsOf(size))

    private fun hundredthsOf(size: Float): Int {
        val share = size * SHARE_FACTOR
        return share.roundToInt()
    }

    private fun textOf(hundredths: Int): String {
        val share = hundredths.coerceAtLeast(1)
        return share.toString()
    }

    private fun lineOf(vararg parts: String): String = lineOf(parts.asList())

    private fun lineOf(parts: List<String>): String = parts.joinToString(separator = SPACE)
}
