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

import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.components.tabs.TabsStyle

/**
 * The look of [SectionTabs].
 *
 * @property tabs the style of the tabs.
 * @property gap the space between the tabs and the outlet of the selected section.
 * @since 1.0.0
 */
@Immutable
public class SectionTabsStyle(
    public val tabs: TabsStyle,
    public val gap: Dp,
) {
    /**
     * Returns a copy of this [SectionTabsStyle] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(tabs: TabsStyle = this.tabs, gap: Dp = this.gap): SectionTabsStyle = SectionTabsStyle(
        tabs = tabs,
        gap = gap,
    )

    override fun equals(other: Any?): Boolean = other is SectionTabsStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "SectionTabsStyle(" +
        "tabs=$tabs, " +
        "gap=$gap)"

    private fun values(): List<Any?> = listOf(
        tabs,
        gap,
    )
}
