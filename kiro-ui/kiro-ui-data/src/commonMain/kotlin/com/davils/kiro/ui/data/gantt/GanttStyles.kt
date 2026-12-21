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

package com.davils.kiro.ui.data.gantt

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current
import com.davils.kiro.ui.data.theme

/**
 * Resolves the [GanttStyle] of a [Gantt] for a theme.
 *
 * Register your own under [GanttStyleKey] in the component styles of a theme to change every gantt chart.
 *
 * @since 1.0.0
 */
public fun interface GanttStyles {
    /**
     * Returns the style of a gantt chart.
     *
     * @param theme the theme whose tokens the style follows.
     * @return the style of a gantt chart.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme): GanttStyle

    /**
     * Holds the default gantt chart styles.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default gantt styles: a side bar with the names, a header with the columns, hairlines between the columns
         * and the lines, solid accent bars, an accent line for today and texts and dates in the language of the theme.
         *
         * @since 1.0.0
         */
        public val Default: GanttStyles = GanttStyles(::defaultGanttStyle)
    }
}

/**
 * The key of the gantt chart styles in the component styles of a theme, named `gantt`.
 *
 * @since 1.0.0
 */
public val GanttStyleKey: StyleKey<GanttStyles> = StyleKey(name = "gantt") { _ -> GanttStyles.Default }

/**
 * Returns the gantt chart style of the current theme.
 *
 * @return the style that the [GanttStyles] registered under [GanttStyleKey] resolve.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun ganttStyle(): GanttStyle = GanttStyleKey.current.resolve(theme)
