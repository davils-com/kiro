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
import com.davils.kiro.ui.components.actionbar.ActionBarStyles
import com.davils.kiro.ui.components.bottomnavigation.BottomNavigationStyles
import com.davils.kiro.ui.components.dock.DockStyles
import com.davils.kiro.ui.components.limelightnav.LimelightNavStyles
import com.davils.kiro.ui.components.menudock.MenuDockSize
import com.davils.kiro.ui.components.menudock.MenuDockStyles
import com.davils.kiro.ui.components.tableofcontents.TableOfContentsStyles
import com.davils.kiro.ui.core.Theme

internal fun navigationBarSamples(): List<ValueSample> {
    val theme = Theme.light()
    val actions = ActionBarStyles.Default.resolve(theme)
    val bottom = BottomNavigationStyles.Default.resolve(theme)
    val dock = DockStyles.Default.resolve(theme)
    val limelight = LimelightNavStyles.Default.resolve(theme)
    val menu = MenuDockStyles.Default.resolve(theme, MenuDockSize.Default)
    val contents = TableOfContentsStyles.Default.resolve(theme)
    return listOf(
        ValueSample(
            name = "ActionBarStyle",
            value = actions,
            copy = actions.copy(),
            changed = actions.copy(closeLabel = "Deselect"),
        ),
        ValueSample(
            name = "BottomNavigationStyle",
            value = bottom,
            copy = bottom.copy(),
            changed = bottom.copy(indicatorColor = Color.Red),
        ),
        ValueSample(
            name = "DockStyle",
            value = dock,
            copy = dock.copy(),
            changed = dock.copy(magnification = 2f),
        ),
        ValueSample(
            name = "LimelightNavStyle",
            value = limelight,
            copy = limelight.copy(),
            changed = limelight.copy(indicatorColor = Color.Red),
        ),
        ValueSample(
            name = "MenuDockStyle",
            value = menu,
            copy = menu.copy(),
            changed = menu.copy(indicatorColor = Color.Red),
        ),
        ValueSample(
            name = "TableOfContentsStyle",
            value = contents,
            copy = contents.copy(),
            changed = contents.copy(trackColor = Color.Red),
        ),
    )
}
