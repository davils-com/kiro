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

package com.davils.kiro.gallery.page

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runSkikoComposeUiTest
import com.davils.kiro.gallery.demo.demos
import com.davils.kiro.gallery.fixture.click
import com.davils.kiro.gallery.fixture.isShown
import com.davils.kiro.gallery.fixture.role
import com.davils.kiro.gallery.fixture.shown
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.ThemeProvider
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldStartWith
import kotlinx.coroutines.runBlocking
import org.jetbrains.compose.resources.MissingResourceException

private const val SETTLE: Long = 1_000L
private const val PREVIEW: String = "Preview"
private const val CODE: String = "Code"
private const val CONTENTS: String = "On this page"
private const val WIDE: Float = 1_600f
private const val NARROW: Float = 1_000f
private const val HEIGHT: Float = 900f

@OptIn(ExperimentalTestApi::class)
class DemoPageTest : FunSpec({
    val single = demos.filter { demo -> demo.sections.size == 1 }
    val menus = demos.first { demo -> demo.name == "Menu" }

    context("source") {
        test("shows the demo file from its imports on") {
            demos.flatMap { demo -> demo.sections }.forEach { section ->
                val source = section.source()

                source shouldStartWith "import "
                source shouldContain "internal fun ${section.file.removeSuffix(".kt")}()"
            }
        }

        test("names the file after the component without spaces and titles the section with its name") {
            val name = "Alert Dialog"
            val section = DemoSection(name = name) {}

            section.file shouldBe "AlertDialogDemo.kt"
            section.title shouldBe name
            DemoSection(name = name, title = "Confirm") {}.file shouldBe "AlertDialogDemo.kt"
            GalleryDemo(name = name, category = GalleryCategory.Overlays) {}.sections.single().name shouldBe name
        }

        test("fails for a component without a demo file") {
            shouldThrow<MissingResourceException> {
                DemoSection(name = "Missing") {}.source()
            }
        }
    }

    context("page") {
        mapOf("light" to Theme.light(), "dark" to Theme.dark()).forEach { (name, theme) ->
            demos.forEach { demo ->
                test("shows ${demo.name} with its files in the $name theme") {
                    shown(theme = theme, autoAdvance = false, content = { DemoPage(demo) }) {
                        waitForIdle()
                        demo.sections.forEach { section -> onNodeWithText(section.file).assertExists() }
                    }
                }
            }
        }

        test("gives every section of a demo its own card with a preview and a code tab") {
            shown(content = { DemoPage(menus) }) {
                menus.sections.forEach { section ->
                    isShown(section.title) shouldBe true
                    onNodeWithText(section.file).assertExists()
                }
                onAllNodesWithText(PREVIEW).assertCountEquals(menus.sections.size)
                onAllNodesWithText(CODE).assertCountEquals(menus.sections.size)
            }
        }

        test("shows the code on its tab with folded imports and the preview again for the next demo") {
            var current by mutableStateOf(single.first())

            shown(content = { DemoPage(current) }) {
                val section = current.sections.single()
                val source = runBlocking { section.source() }
                val import = source.lines().first()
                val imports = source.lines().count { line -> line.startsWith("import ") }
                val body = "internal fun ${section.file.removeSuffix(".kt")}()"
                onNodeWithText(body, substring = true).assertDoesNotExist()
                click(CODE)
                mainClock.advanceTimeBy(SETTLE)
                waitForIdle()
                onNodeWithText(body, substring = true).assertExists()
                onNodeWithText(import).assertDoesNotExist()
                click("Imports ($imports)")
                onNodeWithText(import).assertExists()
                click("Imports ($imports)")
                onNodeWithText(import).assertDoesNotExist()
                current = single.last()
                mainClock.advanceTimeBy(SETTLE)
                waitForIdle()
                onNodeWithText(body, substring = true).assertDoesNotExist()
            }
        }

        test("starts a preview anew") {
            val switch = demos.first { demo -> demo.name == "Switch" }

            shown(content = { DemoCard(section = switch.sections.first()) }) {
                click(role(Role.Switch))
                role(Role.Switch).assertIsOn()
                click(onNodeWithContentDescription("Reset the preview"))
                role(Role.Switch).assertIsOff()
            }
        }
    }

    context("index") {
        test("lists the sections of a page beside it in a wide window and opens one") {
            runSkikoComposeUiTest(size = Size(width = WIDE, height = HEIGHT)) {
                setContent { ThemeProvider(theme = Theme.light()) { DemoScreen(menus) } }

                onNodeWithText(CONTENTS).assertExists()
                menus.sections.forEach { section -> onAllNodesWithText(section.title).assertCountEquals(2) }
                val last = menus.sections.last()
                click(onAllNodesWithText(last.title)[1])
                mainClock.advanceTimeBy(SETTLE)
                waitForIdle()
                onNodeWithText(last.file).assertExists()
            }
        }

        test("leaves the list out in a narrow window and on a page with one section") {
            runSkikoComposeUiTest(size = Size(width = NARROW, height = HEIGHT)) {
                setContent { ThemeProvider(theme = Theme.light()) { DemoScreen(menus) } }

                onNodeWithText(CONTENTS).assertDoesNotExist()
            }
            runSkikoComposeUiTest(size = Size(width = WIDE, height = HEIGHT)) {
                setContent { ThemeProvider(theme = Theme.light()) { DemoScreen(single.first()) } }

                onNodeWithText(CONTENTS).assertDoesNotExist()
            }
        }

        test("marks the last section that was reached") {
            val offsets = mapOf(0 to 0, 1 to 400, 2 to 900)

            activeSectionOf(scroll = 0, offsets = offsets) shouldBe 0
            activeSectionOf(scroll = 399, offsets = offsets) shouldBe 1
            activeSectionOf(scroll = 500, offsets = offsets) shouldBe 1
            activeSectionOf(scroll = 2_000, offsets = offsets) shouldBe 2
            activeSectionOf(scroll = 0, offsets = emptyMap()) shouldBe 0
        }
    }
})
