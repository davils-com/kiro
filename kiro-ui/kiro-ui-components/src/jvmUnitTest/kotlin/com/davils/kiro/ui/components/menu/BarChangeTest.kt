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

package com.davils.kiro.ui.components.menu

import androidx.compose.runtime.Composable
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import com.davils.kiro.ui.components.fixture.Themed
import com.davils.kiro.ui.components.fixture.reducedMotion
import com.davils.kiro.ui.components.menu.fixture.settle
import com.davils.kiro.ui.components.menubar.Menubar
import com.davils.kiro.ui.components.navigationmenu.NavigationMenu
import com.davils.kiro.ui.components.text.Text
import io.kotest.core.spec.style.FunSpec

private const val SERVERS: String = "Servers"
private const val ALARMS: String = "Alarms"
private const val PUMPS: String = "Pumps"
private const val NEW: String = "Admin"
private const val NAVIGATION: String = "navigation menu"
private val areas = listOf(SERVERS, ALARMS, PUMPS)

private fun commandOf(area: String): String = "Open $area"

@Composable
private fun Bar(kind: String, shown: List<String>) {
    if (kind == NAVIGATION) {
        NavigationMenu { shown.forEach { area -> item(label = area) { Text(commandOf(area)) } } }
        return
    }
    Menubar { shown.forEach { area -> menu(label = area) { item(label = commandOf(area), onClick = {}) } } }
}

@OptIn(ExperimentalTestApi::class)
class BarChangeTest : FunSpec({
    listOf("menubar", NAVIGATION).forEach { kind ->
        context("the open menu of a $kind") {
            test("stays open when another comes or goes before it") {
                val shown = areas.toMutableStateList()
                runComposeUiTest {
                    setContent { Themed(theme = reducedMotion) { Bar(kind = kind, shown = shown) } }

                    onNodeWithText(ALARMS).performClick()
                    settle()
                    listOf({ shown.add(index = 0, element = NEW) }, { shown.removeAll(listOf(NEW, SERVERS)) })
                        .forEach { change ->
                            change()
                            settle()
                            onNodeWithText(commandOf(ALARMS)).assertExists()
                            onNodeWithText(commandOf(SERVERS)).assertDoesNotExist()
                            onNodeWithText(commandOf(PUMPS)).assertDoesNotExist()
                        }
                }
            }

            test("closes when it goes and is closed when it comes back") {
                val shown = areas.toMutableStateList()
                runComposeUiTest {
                    setContent { Themed(theme = reducedMotion) { Bar(kind = kind, shown = shown) } }

                    onNodeWithText(ALARMS).performClick()
                    settle()
                    shown.remove(ALARMS)
                    settle()
                    areas.forEach { area -> onNodeWithText(commandOf(area)).assertDoesNotExist() }
                    shown.add(index = 1, element = ALARMS)
                    settle()
                    areas.forEach { area -> onNodeWithText(commandOf(area)).assertDoesNotExist() }
                }
            }
        }
    }
})
