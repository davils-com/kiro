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
package com.davils.kiro.ui.components.fixture

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.docking.layout.DockEdge
import com.davils.kiro.ui.components.docking.layout.DockGroup
import com.davils.kiro.ui.components.docking.layout.DockPanel
import com.davils.kiro.ui.components.docking.layout.DockPlace
import com.davils.kiro.ui.components.docking.layout.DockRules
import com.davils.kiro.ui.components.docking.style.DockAreaStyles
import com.davils.kiro.ui.core.Theme

private const val REPORT: String = "report"
private const val LOG: String = "log"

internal fun dockingSamples(): List<ValueSample> = dockingStyles() + dockingValues()

private fun dockingValues(): List<ValueSample> {
    val group = DockGroup(id = 1, views = listOf(REPORT), active = REPORT)
    val panel = DockPanel(view = LOG, edge = DockEdge.Bottom, isOpen = false)
    val place = DockPlace(x = 1, y = 1)
    return listOf(
        ValueSample(
            name = "DockGroup",
            value = group,
            copy = DockGroup(id = 1, views = listOf(REPORT), active = REPORT),
            changed = DockGroup(id = 2, views = listOf(REPORT), active = REPORT),
        ),
        ValueSample(
            name = "DockPanel",
            value = panel,
            copy = DockPanel(view = LOG, edge = DockEdge.Bottom, isOpen = false),
            changed = DockPanel(view = LOG, edge = DockEdge.Bottom, isOpen = true),
        ),
        ValueSample(
            name = "DockRules",
            value = DockRules(),
            copy = DockRules(),
            changed = DockRules(isToolTabbed = true),
        ),
        ValueSample(
            name = "DockPlace",
            value = place,
            copy = DockPlace(x = 1, y = 1),
            changed = DockPlace(x = 1, y = 1, isMaximized = true),
        ),
    )
}

private fun dockingStyles(): List<ValueSample> {
    val area = DockAreaStyles.Default.resolve(Theme.light())
    return listOf(
        ValueSample(
            name = "DockAreaStyle",
            value = area,
            copy = area.copy(),
            changed = area.copy(leastShare = 1f),
        ),
        ValueSample(
            name = "DockBadgeStyle",
            value = area.badge,
            copy = area.badge.copy(),
            changed = area.badge.copy(container = Color.Red),
        ),
        ValueSample(
            name = "DockDropStyle",
            value = area.drop,
            copy = area.drop.copy(),
            changed = area.drop.copy(rim = 1.dp),
        ),
        ValueSample(
            name = "DockPanelStyle",
            value = area.panels,
            copy = area.panels.copy(),
            changed = area.panels.copy(titleColor = Color.Red),
        ),
        ValueSample(
            name = "DockStripeStyle",
            value = area.stripes,
            copy = area.stripes.copy(),
            changed = area.stripes.copy(container = Color.Red),
        ),
        ValueSample(
            name = "DockTabStyle",
            value = area.tabs,
            copy = area.tabs.copy(),
            changed = area.tabs.copy(maxWidth = 1.dp),
        ),
        ValueSample(
            name = "DockTexts",
            value = area.texts,
            copy = area.texts.copy(),
            changed = area.texts.copy(hide = "Put away"),
        ),
    )
}
