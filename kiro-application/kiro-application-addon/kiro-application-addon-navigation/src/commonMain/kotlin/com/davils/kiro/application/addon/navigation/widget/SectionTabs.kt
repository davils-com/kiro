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

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Modifier
import com.davils.kiro.application.addon.navigation.outlet.Outlet
import com.davils.kiro.application.addon.navigation.route.Section
import com.davils.kiro.application.addon.navigation.stack.PageRouter
import com.davils.kiro.application.addon.navigation.stack.SectionRouter
import com.davils.kiro.translation.core.message.Message
import com.davils.kiro.ui.components.tabs.Tabs
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.translation.text

/**
 * Shows the sections of an entry as `Tabs` and below them the selected section, each with a back stack of its own:
 * selecting a tab selects its section through `SectionRouter.select`, and the stack of every section and the state
 * of its pages stay while another section is shown.
 *
 * @param sections the sections, such as `currentEntry().sections` in the content of a page.
 * @param modifier the modifier of the tabs and the section below them.
 * @param label the label of the tab of a section; by default the title of the first entry of its stack.
 * @param style the look of the tabs.
 * @param content shows the page router of the selected section; by default an [Outlet].
 * @since 1.0.0
 */
@Composable
public fun SectionTabs(
    sections: SectionRouter,
    modifier: Modifier = Modifier,
    label: @Composable (section: Section) -> String = { section -> titleOf(sections, section).text() },
    style: SectionTabsStyle = sectionTabsStyle(),
    content: @Composable (section: Section, pages: PageRouter) -> Unit = { _, pages -> Outlet(pages = pages) },
) {
    val selected by sections.selected.collectAsState()
    val holder = rememberSaveableStateHolder()
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(style.gap)) {
        Tabs(selected = selected, onSelectedChange = sections::select, style = style.tabs) {
            sections.sections.forEach { section -> tab(value = section) { Text(label(section)) } }
        }
        Box(modifier = Modifier.fillMaxWidth().weight(1f)) {
            key(selected) {
                val pages = sections.pages(selected)
                holder.SaveableStateProvider(key = selected.destination.id) { content(selected, pages) }
            }
        }
    }
}

private fun titleOf(sections: SectionRouter, section: Section): Message {
    val stack = sections.pages(section).stack.value
    val first = stack.entries.firstOrNull() ?: return Message.of(section.destination.id)
    return first.title.value
}
