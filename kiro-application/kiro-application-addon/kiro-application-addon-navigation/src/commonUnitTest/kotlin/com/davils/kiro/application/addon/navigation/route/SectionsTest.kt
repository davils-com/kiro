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

package com.davils.kiro.application.addon.navigation.route

import com.davils.kiro.application.addon.navigation.Limits
import com.davils.kiro.application.addon.navigation.ViolationCodes
import com.davils.kiro.application.addon.navigation.fixture.DialogRoute
import com.davils.kiro.application.addon.navigation.fixture.FilesRoute
import com.davils.kiro.application.addon.navigation.fixture.Gate
import com.davils.kiro.application.addon.navigation.fixture.OverviewRoute
import com.davils.kiro.application.addon.navigation.fixture.Panel
import com.davils.kiro.application.addon.navigation.fixture.TabsRoute
import com.davils.kiro.application.addon.navigation.fixture.codesOf
import com.davils.kiro.application.addon.navigation.fixture.screen
import com.davils.kiro.application.core.controller.NoController
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private val OVERVIEW: Destination<OverviewRoute, NoController> = screen(id = "overview", sample = OverviewRoute)

private val FILES: Destination<FilesRoute, NoController> = screen(id = "files", sample = FilesRoute)

class SectionsTest : FunSpec({
    context("controllers and guards") {
        test("need a controller unless its class is unit") {
            codesOf { screen<TabsRoute, Panel>(id = "tabs", sample = TabsRoute) } shouldBe
                setOf(ViolationCodes.MISSING_CONTROLLER)
        }

        test("allow at most the limit of guards") {
            codesOf {
                screen<TabsRoute, NoController>(id = "tabs", sample = TabsRoute) {
                    repeat(Limits.MAX_GUARDS + 1) { guard(Gate()) }
                }
            } shouldBe setOf(ViolationCodes.TOO_MANY)
        }
    }

    context("sections") {
        test("keep their order and destinations") {
            val tabs = screen<TabsRoute, NoController>(id = "tabs", sample = TabsRoute) {
                sections {
                    section(OVERVIEW, OverviewRoute)
                    section(FILES, FilesRoute)
                }
            }
            tabs.sections.map { section -> section.destination } shouldBe listOf(OVERVIEW, FILES)
        }

        test("allow at most the limit of sections, each a different destination") {
            codesOf {
                screen<TabsRoute, NoController>(id = "tabs", sample = TabsRoute) {
                    sections { repeat(Limits.MAX_SECTIONS + 1) { section(OVERVIEW, OverviewRoute) } }
                }
            } shouldBe setOf(ViolationCodes.TOO_MANY, ViolationCodes.DUPLICATE_SECTION)
        }

        test("refuse nested sections and sections that are not pages") {
            val tabs = screen<TabsRoute, NoController>(id = "tabs", sample = TabsRoute) {
                sections { section(OVERVIEW, OverviewRoute) }
            }
            val dialogs = screen<DialogRoute, NoController>(id = "dialogs", sample = DialogRoute) {
                presentation = Presentation.Dialog
            }
            codesOf {
                screen<FilesRoute, NoController>(id = "outer", sample = FilesRoute) {
                    presentation = Presentation.Dialog
                    sections {
                        section(tabs, TabsRoute)
                        section(dialogs, DialogRoute)
                    }
                }
            } shouldBe setOf(ViolationCodes.NESTED_SECTIONS, ViolationCodes.INVALID_PRESENTATION)
        }
    }
})
