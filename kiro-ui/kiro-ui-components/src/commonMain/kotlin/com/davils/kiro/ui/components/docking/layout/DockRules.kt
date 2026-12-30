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
package com.davils.kiro.ui.components.docking.layout

import androidx.compose.runtime.Immutable

/**
 * What the views of a [DockLayout] may do. By default a tool window stays a tool window and a window of its own shows
 * one view.
 *
 * @property isToolTabbed whether a tool window, a view with a home, may stand among the tabs. Without it, it lies on a
 * stripe or alone in a window of its own.
 * @property isWindowShared whether a window of its own may hold several views, with tabs and splits like the main area.
 * Without it, it shows a single view and no tabs.
 * @since 1.0.0
 */
@Immutable
public class DockRules(
    public val isToolTabbed: Boolean = false,
    public val isWindowShared: Boolean = false,
) {
    override fun equals(other: Any?): Boolean =
        other is DockRules && other.isToolTabbed == isToolTabbed && other.isWindowShared == isWindowShared

    override fun hashCode(): Int = listOf(isToolTabbed, isWindowShared).hashCode()

    override fun toString(): String = "DockRules(isToolTabbed=$isToolTabbed, isWindowShared=$isWindowShared)"
}
