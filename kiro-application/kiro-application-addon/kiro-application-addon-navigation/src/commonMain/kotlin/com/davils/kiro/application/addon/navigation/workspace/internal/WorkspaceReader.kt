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
import com.davils.kiro.application.addon.navigation.internal.Names
import com.davils.kiro.application.addon.navigation.route.RouteLink
import com.davils.kiro.application.addon.navigation.route.internal.PercentCodec
import com.davils.kiro.application.addon.navigation.state.SnapshotRefusal
import com.davils.kiro.ui.components.Orientation
import com.davils.kiro.ui.components.docking.layout.DockEdge
import com.davils.kiro.ui.components.docking.layout.DockGroup
import com.davils.kiro.ui.components.docking.layout.DockLayout
import com.davils.kiro.ui.components.docking.layout.DockNode
import com.davils.kiro.ui.components.docking.layout.DockPanel
import com.davils.kiro.ui.components.docking.layout.DockPlace
import com.davils.kiro.ui.components.docking.layout.DockSplit
import com.davils.kiro.ui.components.docking.layout.DockWindow
import com.davils.kore.core.outcome.Outcome
import com.davils.kore.core.outcome.getOrNull

internal class WorkspaceReader(lines: List<String>) {
    private val lines: List<List<String>> = lines.map { line -> line.split(SPACE) }
    private var position: Int = 0
    private var refusal: SnapshotRefusal? = null

    fun read(): Outcome<WorkspaceSnapshot, SnapshotRefusal> {
        val views = all(WorkspaceFormat.VIEW, ::viewOf)
        val homes = all(WorkspaceFormat.HOME, ::homeOf).toMap()
        val sizes = all(WorkspaceFormat.SIZE, ::sizeOf).toMap()
        val panels = all(WorkspaceFormat.PANEL, ::panelOf)
        val root = all(WorkspaceFormat.MAIN) { _ -> nodeOf(depth = 0) }.firstOrNull()
        val windows = all(WorkspaceFormat.WINDOW, ::windowOf)
        val layout = DockLayout.of(
            root = root,
            panels = panels,
            windows = windows,
            homes = homes,
            edgeSizes = sizes,
            rules = WorkspaceFormat.RULES,
        )
        val snapshot = WorkspaceSnapshot(views = views, layout = layout)
        val found = refusal ?: refusalOf(snapshot)
        return found?.let { cause -> Outcome.Failure(cause) } ?: Outcome.Success(snapshot)
    }

    override fun toString(): String = "WorkspaceReader(position=$position)"

    private fun refusalOf(snapshot: WorkspaceSnapshot): SnapshotRefusal? {
        val layout = snapshot.layout
        val declared = snapshot.views.map { view -> view.id }
        val pages = layout.views.filter(::isPage)
        val isTooMany = pages.size > Limits.MAX_VIEWS || layout.homes.size > Limits.MAX_DESTINATIONS
        val tools = layout.views - pages.toSet()
        val isDeclared = declared.toSet().size == declared.size && declared.containsAll(pages)
        val isKnown = isDeclared && layout.homes.keys == tools.toSet()
        return SnapshotRefusal.Malformed.takeIf { position < lines.size }
            ?: SnapshotRefusal.TooManyViews.takeIf { isTooMany }
            ?: SnapshotRefusal.Malformed.takeUnless { isKnown }
    }

    private fun <T : Any> all(word: String, read: (List<String>) -> T?): List<T> {
        val found = mutableListOf<T>()
        while (refusal == null && lines.getOrNull(position)?.first() == word) {
            val words = lines[position]
            position += 1
            read(words.drop(1))?.let { value -> found += value } ?: refused(SnapshotRefusal.Malformed)
        }
        return found
    }

    private fun refused(cause: SnapshotRefusal) {
        refusal = refusal ?: cause
    }

    private fun viewOf(words: List<String>): ViewSnapshot? {
        val id = words.firstOrNull()?.takeIf(::isView)
        val name = words.getOrNull(1)?.let { text -> PercentCodec.decode(text = text, isQuery = false).getOrNull() }
        val links = all(WorkspaceFormat.LINK) { link -> linkOf(link) }
        val isNamed = words.size == 1 || name != null
        when {
            id == null -> refused(SnapshotRefusal.InvalidKind)
            links.size > Limits.MAX_STACK_DEPTH -> refused(SnapshotRefusal.TooManyLinks)
        }
        return id?.takeIf { isNamed && words.size <= VIEW_WORDS }?.let { found ->
            ViewSnapshot(id = found, name = name, links = links)
        }
    }

    private fun linkOf(words: List<String>): RouteLink? {
        val text = words.singleOrNull()
        val link = text?.let { found -> RouteLink.parse(found).getOrNull() }
        if (link?.text != text) refused(SnapshotRefusal.InvalidLink)
        return link
    }

    private fun homeOf(words: List<String>): Pair<String, DockEdge>? {
        val view = words.firstOrNull()?.takeIf { id -> isView(id) && !isPage(id) }
        val edge = edgeOf(words.getOrNull(1))
        if (view == null || edge == null || words.size != 2) return null
        return view to edge
    }

    private fun sizeOf(words: List<String>): Pair<DockEdge, Float>? {
        val edge = edgeOf(words.firstOrNull())
        val size = shareOf(words.getOrNull(1))
        if (edge == null || size == null || words.size != 2) return null
        return edge to size
    }

    private fun panelOf(words: List<String>): DockPanel? {
        val view = words.firstOrNull()?.takeIf(::isView)
        val edge = edgeOf(words.getOrNull(1))
        val state = words.getOrNull(2)
        val isWhole = state in STATES && words.size == PANEL_WORDS
        if (view == null || edge == null || !isWhole) return null
        return DockPanel(
            view = view,
            edge = edge,
            isOpen = state == WorkspaceFormat.OPEN,
            isIconShown = state != WorkspaceFormat.HIDDEN,
        )
    }

    private fun windowOf(words: List<String>): DockWindow? {
        val place = placeOf(words)
        val root = nodeOf(depth = 0)
        val isPlaced = words.isEmpty() || place != null
        if (!isPlaced) refused(SnapshotRefusal.InvalidGeometry)
        return root?.takeIf { isPlaced }?.let { node -> DockWindow(root = node, place = place) }
    }

    private fun placeOf(words: List<String>): DockPlace? {
        val numbers = words.take(NUMBERS).map { word -> numberOf(word) }
        val sizes = words.drop(2).take(2)
        val mode = words.getOrNull(NUMBERS)
        val isMaximized = mode == WorkspaceFormat.MAXIMIZED
        val areSizes = sizes.zip(numbers.drop(2)).all { [word, number] ->
            word == WorkspaceFormat.NONE || (number != null && number in SIZES)
        }
        val [x, y] = listOf(numbers.getOrNull(0), numbers.getOrNull(1)).map { number ->
            number?.takeIf { found -> found in POSITIONS }
        }
        val isKnown = isMaximized || mode == WorkspaceFormat.FLOATING
        val isWhole = areSizes && isKnown && words.size == PLACE_WORDS
        if (x == null || y == null || !isWhole) return null
        return DockPlace(x = x, y = y, width = numbers[2], height = numbers[NUMBERS - 1], isMaximized = isMaximized)
    }

    private fun nodeOf(depth: Int): DockNode? {
        val isReadable = refusal == null && depth < Limits.MAX_VIEWS
        val line = lines.getOrNull(position)
        val words = line?.takeIf { isReadable }.orEmpty()
        position += 1
        val word = words.firstOrNull()
        val group = words.takeIf { word == WorkspaceFormat.GROUP }?.let { found -> groupOf(found.drop(1)) }
        val split = words.takeIf { word == WorkspaceFormat.SPLIT }
        return group ?: split?.let { found -> splitOf(words = found.drop(1), depth = depth) }
    }

    private fun groupOf(words: List<String>): DockGroup? {
        val views = words.drop(1)
        val active = words.firstOrNull()?.takeIf { view -> view in views && views.all(::isView) }
        return active?.let { view -> DockGroup(views = views, active = view) }
    }

    private fun splitOf(words: List<String>, depth: Int): DockSplit? {
        val orientation = Orientation.entries.firstOrNull { found ->
            WorkspaceFormat.nameOf(found) == words.firstOrNull()
        }
        val sizes = words.drop(1).map { word -> shareOf(word) }
        val isShared = sizes.size in PARTS && sizes.all { size -> size != null }
        if (orientation == null || !isShared) return null
        val parts = sizes.map { _ -> nodeOf(depth + 1) }
        val isWhole = parts.all { part -> part != null }
        val split = DockSplit(orientation = orientation, parts = parts.filterNotNull(), sizes = sizes.filterNotNull())
        return split.takeIf { isWhole }
    }

    private fun edgeOf(word: String?): DockEdge? =
        DockEdge.entries.firstOrNull { edge -> WorkspaceFormat.nameOf(edge) == word }

    private fun shareOf(word: String?): Float? {
        val share = numberOf(word.orEmpty())?.takeIf { number -> number in SHARES }
        return share?.let { number -> number.toFloat() / WorkspaceFormat.SHARE_FACTOR }
    }

    private fun numberOf(word: String): Int? = word.toIntOrNull()?.takeIf { number -> number.toString() == word }

    private fun isPage(view: String): Boolean = view.startsWith(HeldView.PAGE)

    private fun isView(id: String): Boolean {
        val number = numberOf(id.removePrefix(HeldView.PAGE))
        val isNumbered = isPage(id) && number != null && number > 0
        return isNumbered || Names.DESTINATION.matches(id)
    }

    private companion object {
        const val SPACE: String = " "
        const val VIEW_WORDS: Int = 2
        const val PANEL_WORDS: Int = 3
        const val NUMBERS: Int = 4
        const val PLACE_WORDS: Int = 5
        val STATES: List<String> = listOf(WorkspaceFormat.OPEN, WorkspaceFormat.CLOSED, WorkspaceFormat.HIDDEN)
        val PARTS: IntRange = 2..Limits.MAX_VIEWS
        val SHARES: IntRange = 1..100 * WorkspaceFormat.SHARE_FACTOR
        val POSITIONS: IntRange = -Limits.MAX_WINDOW_EXTENT..Limits.MAX_WINDOW_EXTENT
        val SIZES: IntRange = 1..Limits.MAX_WINDOW_EXTENT
    }
}
