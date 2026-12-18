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

package com.davils.kiro.application.addon.navigation.widget

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.davils.kiro.application.addon.navigation.bench.Reports
import com.davils.kiro.application.addon.navigation.bench.ReportsRoute
import com.davils.kiro.application.addon.navigation.bench.Themed
import com.davils.kiro.application.addon.navigation.bench.benchUiTest
import com.davils.kiro.application.addon.navigation.bench.waitFor
import com.davils.kiro.application.addon.navigation.outlet.Outlet
import com.davils.kiro.application.addon.navigation.stack.navigate
import com.davils.kiro.ui.components.text.Text
import io.kotest.core.spec.style.FunSpec

@OptIn(ExperimentalTestApi::class)
class SectionTabsTest : FunSpec({
    context("section tabs") {
        test("show the sections as tabs and the selected one in an outlet of its own") {
            benchUiTest { bench ->
                setContent { Themed { Outlet(pages = bench.pages) } }
                val _ = bench.real { pages.navigate(Reports, ReportsRoute) {} }
                waitFor("Charts page")
                onNodeWithText("Charts").assertIsSelected()
                onNodeWithText("Tables").performClick()
                waitFor("Tables page")
                onNodeWithText("Tables").assertIsSelected()
            }
        }

        test("take the labels and the content of the sections from their slots") {
            benchUiTest { bench ->
                val _ = bench.real { pages.navigate(Reports, ReportsRoute) {} }
                val sections = bench.sections()
                setContent {
                    Themed {
                        SectionTabs(
                            sections = sections,
                            label = { section -> "Tab ${section.destination.id}" },
                            content = { section, _ -> Text("Shown ${section.destination.id}") },
                        )
                    }
                }
                onNodeWithText("Tab reports.charts").assertExists()
                onNodeWithText("Shown reports.charts").assertExists()
                onNodeWithText("Tab reports.tables").performClick()
                waitFor("Shown reports.tables")
            }
        }
    }
})
