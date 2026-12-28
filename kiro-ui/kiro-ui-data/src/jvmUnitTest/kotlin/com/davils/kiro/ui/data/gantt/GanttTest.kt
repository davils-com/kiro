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

package com.davils.kiro.ui.data.gantt

import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.ScrollWheel
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.test.withKeyDown
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.davils.kiro.translation.core.format.DateFields
import com.davils.kiro.translation.core.format.DateLength
import com.davils.kiro.translation.core.format.DateStyle
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.data.fixture.DayChart
import com.davils.kiro.ui.data.fixture.GanttShown
import com.davils.kiro.ui.data.fixture.Themed
import com.davils.kiro.ui.data.fixture.announcing
import com.davils.kiro.ui.data.fixture.formatsOf
import com.davils.kiro.ui.data.fixture.runLoggingComposeUiTest
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.ints.shouldBeLessThan
import io.kotest.matchers.shouldBe
import kotlinx.datetime.LocalDate

private const val LAST_YEAR: Int = 9_999
private const val BEYOND: Int = 20_240
private const val DENSEST: Float = 4f
private const val YEAR: Int = 2027
private const val DESIGN: String = "Design"
private const val BUILD: String = "Build"
private const val LAUNCH: String = "Launch"
private const val WEB: String = "Web"
private const val WIDE: Float = 1200f
private const val DAY: Float = 32f
private const val BUILD_DAYS: Int = 13
private const val HEADERS: Int = 200

private val labelled: SemanticsMatcher = SemanticsMatcher.keyIsDefined(SemanticsProperties.Text)

private fun planUntil(end: LocalDate): List<GanttFeature> =
    listOf(GanttFeature(id = DESIGN, name = DESIGN, start = february(day = 3), end = end))

private fun day(month: Int, day: Int): LocalDate = LocalDate(year = YEAR, month = month, day = day)

private fun february(day: Int): LocalDate = day(month = 2, day = day)

private val plan: List<GanttFeature> = listOf(
    GanttFeature(id = DESIGN, name = DESIGN, start = february(day = 3), end = february(day = 5), group = WEB),
    GanttFeature(id = BUILD, name = BUILD, start = february(day = 8), end = february(day = 20), group = WEB),
    GanttFeature(id = LAUNCH, name = LAUNCH, start = day(month = 2, day = 24), end = day(month = 2, day = 24)),
)

private val release: GanttMarker = GanttMarker(id = "beta", label = "Beta", date = day(month = 2, day = 15))

private val long: DateStyle = DateStyle(length = DateLength.Long)

private val short: DateStyle = DateStyle(fields = DateFields.YearMonth, length = DateLength.Short)

private val caption: DateStyle = DateStyle(fields = DateFields.YearMonth, length = DateLength.Long)

@OptIn(ExperimentalTestApi::class)
class GanttTest : FunSpec({
    val light = Theme.light()
    val styles = GanttStyles.Default

    context("styles") {
        test("derive the side bar, the bars and the columns from the tokens") {
            val style = styles.resolve(light)
            val colors = light.colors

            style.sidebarWidth shouldBe light.spacing(steps = 56f)
            style.cellPadding shouldBe light.spacing(steps = 2f)
            style.rowMinHeight shouldBe light.sizes.md.height
            style.headerMinHeight shouldBe light.sizes.sm.height
            style.barHeight shouldBe light.sizes.xs.height
            style.barShape shouldBe light.radii.shape(light.radii.sm)
            style.barColors.container.default shouldBe colors.accent.solid
            style.barColors.container.hovered shouldBe colors.accent.hover
            style.grid shouldBe Border(width = light.borders.thin, color = colors.stroke.hairline)
            style.todayColor shouldBe colors.status.critical.content
            style.todayWidth shouldBe light.borders.thick
            style.dayWidth shouldBe light.spacing(steps = 8f)
            style.monthWidth shouldBe light.spacing(steps = 30f)
            style.quarterWidth shouldBe light.spacing(steps = 40f)
            style.nameStyle.fontSize shouldBe light.typography.scale.sm.fontSize
            style.hashCode() shouldBe styles.resolve(light).hashCode()
        }

        test("write the columns and the days in the language of the theme") {
            val formats = formatsOf("de")
            val german = styles.resolve(light.copy(formats = formats))
            val start = day(month = 2, day = 3)
            val end = day(month = 2, day = 5)

            german.sidebarTitle shouldBe "Vorhaben"
            german.todayLabel shouldBe "Heute"
            german.quarterText(2, YEAR) shouldBe "Q2 2027"
            german.dayText(start) shouldBe "3"
            german.datesText(start, end) shouldBe "${formats.date(start, long)} bis ${formats.date(end, long)}"
            german.datesText(start, start) shouldBe formats.date(start, long)
        }
    }

    context("the chart") {
        test("shows the names, the groups, the columns, today and the markers") {
            runComposeUiTest {
                setContent {
                    Themed {
                        Gantt(
                            features = plan,
                            onChange = {},
                            markers = listOf(release),
                            today = day(month = 2, day = 10),
                        )
                    }
                }

                onNodeWithText("Features").assertExists()
                onNodeWithText(WEB).assertExists()
                onNodeWithText(LAUNCH).assertExists()
                onNodeWithText("Beta").assertExists()
                onNodeWithText("Today").assertExists()
                onNodeWithText(light.formats.date(day(month = 2, day = 1), short)).assertExists()
            }
        }

        test("moves along the time line with the wheel alone") {
            runComposeUiTest {
                setContent {
                    Themed { Gantt(features = plan, onChange = {}, modifier = Modifier.width(400.dp)) }
                }

                val bar = SemanticsMatcher("the bar of the design") { node ->
                    val spoken = node.config.getOrNull(SemanticsProperties.ContentDescription).orEmpty()
                    spoken.any { text -> text.startsWith(DESIGN) }
                }
                val before = onNode(bar).fetchSemanticsNode().positionInRoot.x
                onRoot().performMouseInput {
                    moveTo(Offset(x = 380f, y = 100f))
                    scroll(delta = 1f, scrollWheel = ScrollWheel.Vertical)
                }
                waitForIdle()
                (onNode(bar).fetchSemanticsNode().positionInRoot.x < before) shouldBe true
            }
        }

        test("labels the columns by quarter or by day with the months above them") {
            runComposeUiTest {
                setContent {
                    Themed {
                        Gantt(features = plan, onChange = {}, range = GanttRange.Quarterly)
                    }
                }

                onNodeWithText("Q1 2027").assertExists()
                onNodeWithText("Q4 2026").assertExists()
            }
            runComposeUiTest {
                setContent {
                    Themed {
                        Gantt(features = plan, onChange = {}, range = GanttRange.Daily)
                    }
                }

                onNodeWithText(light.formats.date(day(month = 2, day = 1), caption)).assertExists()
                onNodeWithText("28").assertExists()
            }
        }

        test("widens the bars with the zoom") {
            runComposeUiTest {
                setContent {
                    Themed {
                        CompositionLocalProvider(LocalDensity provides Density(density = 1f)) {
                            Gantt(features = plan, onChange = {}, range = GanttRange.Daily, zoom = 2f)
                        }
                    }
                }

                val bar = onNodeWithContentDescription(BUILD).fetchSemanticsNode()
                bar.size.width shouldBe BUILD_DAYS * DAY.toInt() * 2
            }
        }
    }

    context("a plan far into the future") {
        GanttRange.entries.forEach { range ->
            listOf(LAST_YEAR, BEYOND).forEach { year ->
                listOf(1f, 2f, DENSEST).forEach { density ->
                    test("is drawn and says its days: $range until $year at a density of $density") {
                        val end = LocalDate(year = year, month = 12, day = 31)
                        runComposeUiTest {
                            setContent {
                                Themed {
                                    CompositionLocalProvider(LocalDensity provides Density(density = density)) {
                                        Gantt(features = planUntil(end), onChange = {}, range = range, zoom = 4f)
                                    }
                                }
                            }

                            val config = onNodeWithContentDescription(DESIGN).fetchSemanticsNode().config
                            config.getOrNull(SemanticsProperties.StateDescription) shouldBe
                                styles.resolve(light).datesText(february(day = 3), end)
                        }
                    }
                }
            }
        }
    }

    context("a long plan") {
        listOf(
            Triple(first = GanttRange.Daily, second = 4f, third = LocalDate(year = 2029, month = 12, day = 31)),
            Triple(first = GanttRange.Daily, second = 1f, third = LocalDate(year = 2039, month = 1, day = 31)),
            Triple(first = GanttRange.Monthly, second = 4f, third = LocalDate(year = 2052, month = 1, day = 31)),
        ).forEach { [range, zoom, end] ->
            test("is drawn with the columns that can be seen: $range until $end at a zoom of $zoom") {
                runComposeUiTest {
                    setContent {
                        Themed {
                            CompositionLocalProvider(LocalDensity provides Density(density = 2f)) {
                                Gantt(features = planUntil(end), onChange = {}, range = range, zoom = zoom)
                            }
                        }
                    }

                    onNodeWithContentDescription(DESIGN).assertExists()
                    onAllNodes(labelled).fetchSemanticsNodes().size shouldBeLessThan HEADERS
                }
            }
        }
    }

    context("the keys") {
        test("move the focused bar by a day, move its end with Shift and go from bar to bar") {
            val changes = runLoggingComposeUiTest<GanttFeature> { log ->
                setContent { Themed { Gantt(features = plan, onChange = log) } }

                onNodeWithContentDescription(DESIGN).requestFocus()
                onRoot().performKeyInput { pressKey(Key.DirectionRight) }
                onRoot().performKeyInput { withKeyDown(Key.ShiftLeft) { pressKey(Key.DirectionRight) } }
                onRoot().performKeyInput { pressKey(Key.DirectionDown) }
                onNodeWithContentDescription(BUILD).assertIsFocused()
                onRoot().performKeyInput { pressKey(Key.DirectionDown) }
                onRoot().performKeyInput { withKeyDown(Key.ShiftLeft) { pressKey(Key.DirectionLeft) } }
                onRoot().performKeyInput { pressKey(Key.DirectionLeft) }
                onRoot().performKeyInput { pressKey(Key.DirectionUp) }
                onNodeWithContentDescription(BUILD).assertIsFocused()
                onRoot().performKeyInput { withKeyDown(Key.CtrlLeft) { pressKey(Key.DirectionRight) } }
            }

            changes shouldBe listOf(
                plan[0].copy(start = day(month = 2, day = 4), end = day(month = 2, day = 6)),
                plan[0].copy(end = day(month = 2, day = 6)),
                plan[2].copy(start = day(month = 2, day = 23), end = day(month = 2, day = 23)),
            )
        }

        test("announce the new days and mirror the arrows in a language read from right to left") {
            announcing(
                content = {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Gantt(features = plan, onChange = {})
                    }
                },
            ) { announcer ->
                onNodeWithContentDescription(DESIGN).requestFocus()
                onRoot().performKeyInput { pressKey(Key.DirectionLeft) }
                waitForIdle()
                val style = styles.resolve(light)
                val said = style.datesText(day(month = 2, day = 4), day(month = 2, day = 6))
                announcer.announcements.map { (text, _) -> text } shouldContain said
            }
        }
    }

    context("a screen reader") {
        test("hears the days of a bar and gets the changes as actions, without ending before the start") {
            val changes = runLoggingComposeUiTest<GanttFeature> { log ->
                setContent { Themed { Gantt(features = plan, onChange = log) } }

                val config = onNodeWithContentDescription(LAUNCH).fetchSemanticsNode().config
                val actions = config.getOrNull(SemanticsActions.CustomActions).orEmpty()
                config.getOrNull(SemanticsProperties.StateDescription) shouldBe
                    light.formats.date(day(month = 2, day = 24), long)
                actions.map { action -> action.label } shouldBe
                    listOf("Move a day earlier", "Move a day later", "End a day later")
                actions.last().action() shouldBe true
            }

            changes shouldBe listOf(plan[2].copy(end = day(month = 2, day = 25)))
        }
    }

    context("the pointer") {
        test("tells the callback of now about a drag") {
            val changes = runLoggingComposeUiTest<String> { log ->
                var name by mutableStateOf("old")
                setContent {
                    val current = name
                    Themed {
                        CompositionLocalProvider(LocalDensity provides Density(density = 1f)) {
                            Gantt(
                                features = plan,
                                onChange = { _ -> log(current) },
                                modifier = Modifier.width(WIDE.dp),
                                range = GanttRange.Daily,
                            )
                        }
                    }
                }

                fun drag() {
                    val _ = onNodeWithContentDescription(DESIGN).performMouseInput {
                        moveTo(center)
                        press()
                        moveBy(Offset(x = DAY, y = 0f))
                        moveBy(Offset(x = DAY, y = 0f))
                        release()
                    }
                }
                drag()
                name = "new"
                waitForIdle()
                drag()
            }

            changes shouldBe listOf("old", "new")
        }

        listOf<Pair<String, (GanttShown) -> GanttShown>>(
            "another bar" to { shown ->
                shown.copy(features = plan.dropLast(1) + plan.last().copy(end = day(month = 3, day = 9)))
            },
            "today" to { shown -> shown.copy(today = day(month = 3, day = 2)) },
            "a marker" to { shown -> shown.copy(markers = listOf(release.copy(date = day(month = 1, day = 20)))) },
            "the group of the bar" to { shown ->
                shown.copy(features = listOf(plan.first().copy(group = LAUNCH)) + plan.drop(1))
            },
        ).forEach { [name, change] ->
            test("goes on with a drag when $name changes meanwhile") {
                val changes = runLoggingComposeUiTest<GanttFeature> { log ->
                    var shown by mutableStateOf(GanttShown(features = plan))
                    setContent { DayChart(shown = shown, onChange = log) }

                    onNodeWithContentDescription(DESIGN).performMouseInput {
                        moveTo(center)
                        press()
                        moveBy(Offset(x = DAY, y = 0f))
                    }
                    shown = change(shown)
                    waitForIdle()
                    onNodeWithContentDescription(DESIGN).performMouseInput {
                        moveBy(Offset(x = DAY, y = 0f))
                        release()
                    }
                }

                changes.map { feature -> feature.start to feature.end } shouldBe
                    listOf(day(month = 2, day = 5) to day(month = 2, day = 7))
            }
        }

        test("shows the days of the plan again when a drag ends without a release") {
            runComposeUiTest {
                var shown by mutableStateOf(GanttShown(features = plan))
                setContent { DayChart(shown = shown, onChange = {}) }

                onNodeWithContentDescription(DESIGN).performMouseInput {
                    moveTo(center)
                    press()
                    moveBy(Offset(x = DAY, y = 0f))
                }
                shown = shown.copy(density = 2f)
                waitForIdle()

                val config = onNodeWithContentDescription(DESIGN).fetchSemanticsNode().config
                config.getOrNull(SemanticsProperties.StateDescription) shouldBe
                    styles.resolve(light).datesText(plan.first().start, plan.first().end)
            }
        }

        test("drags a bar to other days and drags its end to change its last day") {
            val changes = runLoggingComposeUiTest<GanttFeature> { log ->
                setContent {
                    Themed {
                        CompositionLocalProvider(LocalDensity provides Density(density = 1f)) {
                            Gantt(
                                features = plan,
                                onChange = log,
                                modifier = Modifier.width(WIDE.dp),
                                range = GanttRange.Daily,
                            )
                        }
                    }
                }

                onNodeWithContentDescription(DESIGN).performMouseInput {
                    moveTo(center)
                    press()
                    moveBy(Offset(x = DAY, y = 0f))
                    moveBy(Offset(x = DAY, y = 0f))
                    release()
                }
                onNodeWithContentDescription(BUILD).performMouseInput {
                    moveTo(Offset(x = width - 2f, y = height / 2f))
                    press()
                    moveBy(Offset(x = DAY, y = 0f))
                    moveBy(Offset(x = DAY, y = 0f))
                    release()
                }
            }

            changes shouldBe listOf(
                plan[0].copy(start = day(month = 2, day = 5), end = day(month = 2, day = 7)),
                plan[1].copy(end = day(month = 2, day = 22)),
            )
        }
    }
})
