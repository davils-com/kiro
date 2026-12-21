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

package com.davils.kiro.ui.ai.task

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.davils.kiro.ui.ai.theme
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current

/**
 * Resolves the [TaskStyle] of a [Task] for a theme.
 *
 * Register your own under [TaskStyleKey] in the component styles of a theme to change every task.
 *
 * @since 1.0.0
 */
public fun interface TaskStyles {
    /**
     * Returns the style of a task.
     *
     * @param theme the theme whose tokens the style follows.
     * @return the style of a task.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme): TaskStyle

    /**
     * Holds the default task styles.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default task styles: a quiet header with a list icon, items in the subtle color along a hairline, and
         * files as outlined badges, sized from the controls of the theme.
         *
         * @since 1.0.0
         */
        public val Default: TaskStyles = TaskStyles(::defaultTaskStyle)
    }
}

/**
 * The key of the task styles in the component styles of a theme, named `task`.
 *
 * @since 1.0.0
 */
public val TaskStyleKey: StyleKey<TaskStyles> = StyleKey(name = "task") { _ -> TaskStyles.Default }

/**
 * Returns the task style of the current theme.
 *
 * @return the style that the [TaskStyles] registered under [TaskStyleKey] resolve.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun taskStyle(): TaskStyle = TaskStyleKey.current.resolve(theme)
