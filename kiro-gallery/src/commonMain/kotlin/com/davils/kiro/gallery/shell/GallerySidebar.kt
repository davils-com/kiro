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

package com.davils.kiro.gallery.shell

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.application.addon.navigation.appearance.AppearanceState
import com.davils.kiro.application.addon.navigation.menu.MenuTree
import com.davils.kiro.application.addon.navigation.widget.MenuSidebar
import com.davils.kiro.application.addon.navigation.widget.MenuSidebarGroups
import com.davils.kiro.gallery.demo.demos
import com.davils.kiro.gallery.navigation.searchOf
import com.davils.kiro.gallery.texts.GalleryTexts
import com.davils.kiro.gallery.theme
import com.davils.kiro.ui.components.label.Label
import com.davils.kiro.ui.components.sidebar.SidebarBrand
import com.davils.kiro.ui.components.sidebar.SidebarInput
import com.davils.kiro.ui.components.switch.Switch
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.translation.LocalFormats
import com.davils.kiro.ui.core.translation.text
import com.davils.kiro.ui.icons.lucide.Component
import com.davils.kiro.ui.icons.lucide.Lucide
import kotlinx.coroutines.launch

@Composable
internal fun GallerySidebar(menu: MenuTree, appearance: AppearanceState, modifier: Modifier = Modifier) {
    var query by remember { mutableStateOf("") }
    MenuSidebar(
        menu = menu,
        modifier = modifier,
        groups = MenuSidebarGroups.Collapsible,
        filter = searchOf(query = query, formats = LocalFormats.current),
        groupBadge = { _, count -> "$count" },
        header = {
            SidebarBrand(
                title = "Kiro UI",
                logo = Lucide.Component,
                subtitle = GalleryTexts.shell.components(demos.size.toLong()).text(),
            )
            SidebarInput(
                value = query,
                onValueChange = { typed -> query = typed },
                placeholder = GalleryTexts.shell.search.text(),
            )
        },
        empty = {
            Text(
                text = GalleryTexts.shell.nothingFound(query).text(),
                modifier = Modifier.fillMaxWidth().padding(8.dp),
                color = theme.colors.mutedForeground,
            )
        },
        footer = {
            LanguageSelect()
            DarkSwitch(appearance)
        },
    )
}

@Composable
private fun DarkSwitch(appearance: AppearanceState) {
    val scope = rememberCoroutineScope()
    val isEnforced by appearance.modeEnforcement.collectAsState()
    Row(
        modifier = Modifier.padding(8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Switch(
            checked = theme.isDark,
            onCheckedChange = { dark -> val _ = scope.launch { val _ = appearance.showDark(dark) } },
            enabled = !isEnforced,
        )
        Label(text = GalleryTexts.shell.dark.text())
    }
}
