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

package com.davils.kiro.application.addon.navigation.workspace

import com.davils.kaml.serialization.YamlFormat
import com.davils.kaml.serialization.yamlFormat
import com.davils.kiro.application.addon.navigation.Limits
import com.davils.kiro.application.addon.navigation.route.RouteLink
import com.davils.kiro.application.addon.navigation.state.SnapshotRefusal
import com.davils.kiro.application.addon.navigation.workspace.internal.ViewSnapshot
import com.davils.kiro.application.addon.navigation.workspace.internal.WorkspaceRecords
import com.davils.kiro.application.addon.navigation.workspace.internal.WorkspaceSnapshot
import com.davils.kiro.application.addon.navigation.workspace.internal.record.AreaRecord
import com.davils.kiro.application.addon.navigation.workspace.internal.record.EdgeRecord
import com.davils.kiro.application.addon.navigation.workspace.internal.record.PanelRecord
import com.davils.kiro.application.addon.navigation.workspace.internal.record.PanelState
import com.davils.kiro.application.addon.navigation.workspace.internal.record.PlaceRecord
import com.davils.kiro.application.addon.navigation.workspace.internal.record.SplitRecord
import com.davils.kiro.application.addon.navigation.workspace.internal.record.ViewRecord
import com.davils.kiro.application.addon.navigation.workspace.internal.record.WindowRecord
import com.davils.kiro.ui.components.docking.layout.DockEdge
import com.davils.kiro.ui.components.docking.layout.DockLayout
import com.davils.kiro.ui.components.docking.layout.DockPlace
import com.davils.kiro.ui.components.docking.layout.DockSide
import com.davils.kiro.ui.components.docking.layout.DockTarget
import com.davils.kore.core.outcome.failureOrNull
import com.davils.kore.core.outcome.getOrNull
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.property.Arb
import io.kotest.property.arbitrary.bind
import io.kotest.property.arbitrary.boolean
import io.kotest.property.arbitrary.element
import io.kotest.property.arbitrary.int
import io.kotest.property.arbitrary.list
import io.kotest.property.arbitrary.string
import io.kotest.property.checkAll
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString

private const val STEPS: Int = 40
private const val ICONS: Int = 3
private const val HALF: Int = 5_000
private const val HEADER: String = "kiro-workspace 1"
private const val PAGE: String = "view #1 Report"
private const val PAGE_LINK: String = "link /servers/3"
private const val MAIN: String = "main"
private const val GROUP: String = "group #1 #1"

private val format: YamlFormat = yamlFormat {}

private val TOOLS: List<String> = listOf("notices", "problems")
private val VIEWS: List<String> = TOOLS + listOf("#1", "#2", "#3", "#4", "#12")

private val places: Arb<DockPlace> = Arb.bind(
    genA = Arb.int(range = -Limits.MAX_WINDOW_EXTENT..Limits.MAX_WINDOW_EXTENT),
    genB = Arb.int(range = 1..Limits.MAX_WINDOW_EXTENT),
    genC = Arb.boolean(),
) { position, size, isSet ->
    DockPlace(x = position, y = -position, width = size.takeIf { isSet }, height = size, isMaximized = !isSet)
}

private val moves: Arb<(DockLayout) -> DockLayout> = Arb.bind(
    genA = Arb.element(VIEWS),
    genB = places,
    genC = Arb.element(DockSide.entries),
    genD = Arb.element(DockEdge.entries),
    genE = Arb.int(range = 0..STEPS),
) { view, place, side, edge, choice ->
    { layout ->
        val group = layout.groups.getOrNull(choice % (layout.groups.size + 1))?.id ?: -1
        val targets = listOf(
            DockTarget.Tab(group = group),
            DockTarget.Beside(group = group, side = side),
            DockTarget.Rim(side = side),
            DockTarget.Window(place),
        )
        val moved = layout.move(view = view, target = targets[choice % targets.size])
        val tool = TOOLS[choice % TOOLS.size]
        val settled = moved.settle(view = tool, edge = edge, isOpen = choice % 2 == 0)
        val shown = settled.showIcon(view = tool, isShown = choice % ICONS != 0)
        shown.resize(edge = edge, size = choice + 1f).resize(split = choice, sizes = listOf(choice + 1f, 1f))
    }
}

private const val LINK: String = "/servers/3"

private const val END_SIZE: Int = 3_000

private fun placesOf(layout: DockLayout): List<DockPlace?> = layout.windows.map { window -> window.place }

private fun textOf(lines: List<String>): String = lines.joinToString(separator = "\n")

private fun refusalOf(lines: List<String>): SnapshotRefusal =
    checkNotNull(WorkspaceRecord.parse(textOf(lines)).failureOrNull())

private fun refusalOf(record: WorkspaceRecord): SnapshotRefusal? = WorkspaceRecords.snapshotOf(record).failureOrNull()

private fun record(view: ViewRecord, vararg areas: AreaRecord): WorkspaceRecord =
    WorkspaceRecord(views = listOf(view), main = areas.asList())

private fun refusalOf(vararg lines: String): SnapshotRefusal = refusalOf(lines.asList())

private fun settledOf(actions: List<(DockLayout) -> DockLayout>): DockLayout {
    val layout = actions.fold(DockLayout.EMPTY) { found, action -> action(found) }
    val homeless = layout.views.filter { view -> view in TOOLS && view !in layout.homes }
    return homeless.fold(layout) { found, view -> found.remove(view) }
}

class WorkspaceRecordTest : FunSpec({
    context("the record of a workspace") {
        test("is read as it was kept, for any layout and any title") {
            checkAll(Arb.list(gen = moves, range = 0..STEPS), Arb.string(maxSize = STEPS)) { actions, title ->
                val layout = settledOf(actions)
                val pages = layout.views.filterNot { view -> view in TOOLS }
                val link = checkNotNull(RouteLink.parse(LINK).getOrNull())
                val name = title.ifEmpty { null }
                val views = pages.map { id -> ViewSnapshot(id = id, name = name, links = listOf(link)) }
                val record = WorkspaceRecords.recordOf(WorkspaceSnapshot(views = views, layout = layout))
                val read = checkNotNull(WorkspaceRecords.snapshotOf(record).getOrNull())

                WorkspaceRecords.recordOf(read) shouldBe record
                format.decodeFromString<WorkspaceRecord>(format.encodeToString(record)) shouldBe record
                read.layout.views shouldBe layout.views
                read.layout.shown shouldBe layout.shown
                read.layout.panels shouldBe layout.panels
                read.layout.homes shouldBe layout.homes
                placesOf(read.layout) shouldBe placesOf(layout)
                read.views.map { view -> view.name } shouldBe views.map { view -> view.name }
            }
        }

        test("is refused where a part of it does not fit the others") {
            val page = ViewRecord(id = "#1", links = listOf(LINK))
            val group = AreaRecord(views = listOf("#1"), active = "#1")
            val split = AreaRecord(split = SplitRecord.Horizontal, shares = listOf(HALF, HALF))
            val whole = WorkspaceRecord(views = listOf(page), main = listOf(group))
            val far = WindowRecord(place = PlaceRecord(x = 1, y = 2, width = 0), areas = listOf(group))
            refusalOf(whole) shouldBe null
            refusalOf(WorkspaceRecord.EMPTY) shouldBe null
            refusalOf(record(page, group, group)) shouldBe SnapshotRefusal.Malformed
            refusalOf(record(page, split, group)) shouldBe SnapshotRefusal.Malformed
            refusalOf(record(page, AreaRecord(views = listOf("#1")))) shouldBe SnapshotRefusal.Malformed
            refusalOf(record(page, AreaRecord(views = listOf("#1 #2"), active = "#1 #2"))) shouldBe
                SnapshotRefusal.Malformed
            refusalOf(WorkspaceRecord(views = listOf(page), windows = listOf(far))) shouldBe
                SnapshotRefusal.InvalidGeometry
            refusalOf(WorkspaceRecord(edges = mapOf(EdgeRecord.End to 0))) shouldBe SnapshotRefusal.Malformed
        }

        test("shows how much it holds, and never a link") {
            val record = WorkspaceRecord(views = listOf(ViewRecord(id = "#1", links = listOf(LINK))))
            "$record" shouldBe "WorkspaceRecord(views=1, panels=0, windows=0)"
            record.hashCode() shouldBe WorkspaceRecord(views = record.views).hashCode()
        }
    }

    context("the text from before the record") {
        test("never fails with an exception, whatever is broken") {
            val whole = listOf(
                HEADER,
                PAGE,
                PAGE_LINK,
                "home log bottom",
                "size end $END_SIZE",
                "panel log bottom open",
                MAIN,
                GROUP,
            )
            checkAll(Arb.int(whole.indices), Arb.string(maxSize = STEPS), Arb.boolean()) { index, text, isReplaced ->
                val after = whole.drop(index + 1)
                val rest = whole.take(index) + text + after.takeIf { isReplaced }.orEmpty()
                val _ = WorkspaceRecord.parse(textOf(rest))
            }
            val kept = checkNotNull(WorkspaceRecord.parse(textOf(whole)).getOrNull())
            kept shouldBe WorkspaceRecord(
                views = listOf(ViewRecord(id = "#1", name = "Report", links = listOf(LINK))),
                homes = mapOf("log" to EdgeRecord.Bottom),
                edges = mapOf(EdgeRecord.End to END_SIZE),
                panels = listOf(PanelRecord(view = "log", edge = EdgeRecord.Bottom, state = PanelState.Open)),
                main = listOf(AreaRecord(views = listOf("#1"), active = "#1")),
            )
        }

        test("is refused with its reason") {
            refusalOf("") shouldBe SnapshotRefusal.Malformed
            refusalOf("kiro-workspace 2") shouldBe SnapshotRefusal.UnsupportedVersion
            refusalOf(HEADER, "x".repeat(Limits.MAX_WORKSPACE_LENGTH)) shouldBe SnapshotRefusal.TooLarge
            refusalOf(HEADER, "view Report") shouldBe SnapshotRefusal.InvalidKind
            refusalOf(HEADER, PAGE, "link servers") shouldBe SnapshotRefusal.InvalidLink
            refusalOf(HEADER, PAGE, PAGE_LINK, "window 1 2 0 4 floating", GROUP) shouldBe
                SnapshotRefusal.InvalidGeometry
            refusalOf(HEADER, PAGE, MAIN, "group #2 #1") shouldBe SnapshotRefusal.Malformed
            refusalOf(HEADER, MAIN, GROUP) shouldBe SnapshotRefusal.Malformed
            refusalOf(HEADER, PAGE, PAGE, MAIN, GROUP) shouldBe SnapshotRefusal.Malformed
            refusalOf(HEADER, "panel log bottom open") shouldBe SnapshotRefusal.Malformed
            refusalOf(HEADER, "home #1 bottom") shouldBe SnapshotRefusal.Malformed
            refusalOf(HEADER, "size end 03000") shouldBe SnapshotRefusal.Malformed
            refusalOf(HEADER, PAGE, MAIN, "split horizontal 5000 5000", GROUP) shouldBe SnapshotRefusal.Malformed
            refusalOf(HEADER, PAGE, MAIN, "split horizontal 10000", GROUP) shouldBe SnapshotRefusal.Malformed
        }

        test("holds no more views, links and levels than it may") {
            val pages = (1..Limits.MAX_VIEWS + 1).map { number -> "#$number" }
            val group = (listOf("group", pages.first()) + pages).joinToString(separator = " ")
            val many = listOf(HEADER) + pages.map { id -> "view $id" } + MAIN + group
            refusalOf(many) shouldBe SnapshotRefusal.TooManyViews

            val links = List(Limits.MAX_STACK_DEPTH + 1) { _ -> PAGE_LINK }
            refusalOf(listOf(HEADER, PAGE) + links + MAIN + GROUP) shouldBe SnapshotRefusal.TooManyLinks

            val levels = List(Limits.MAX_WORKSPACE_LENGTH / STEPS) { _ -> "split vertical 1 1" }
            refusalOf(listOf(HEADER, MAIN) + levels) shouldBe SnapshotRefusal.Malformed
        }
    }
})
