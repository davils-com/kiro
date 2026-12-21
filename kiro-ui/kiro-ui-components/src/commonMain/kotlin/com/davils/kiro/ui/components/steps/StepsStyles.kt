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

package com.davils.kiro.ui.components.steps

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.davils.kiro.ui.components.theme
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current

/**
 * Resolves the [StepsStyle] of [Steps] for a theme.
 *
 * Register your own under [StepsStyleKey] in the component styles of a theme to change all steps.
 *
 * @since 1.0.0
 */
public fun interface StepsStyles {
    /**
     * Returns the style of steps.
     *
     * @param theme the theme whose tokens the style follows.
     * @param size the size of the indicators and the texts.
     * @return the style of steps.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme, size: StepsSize): StepsStyle

    /**
     * Holds the default steps styles.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default steps styles: round indicators sized by the control sizes of the theme, filled with the accent
         * color once a step is done, hairlines between the steps, and numbers and spoken states in the language of the
         * theme.
         *
         * @since 1.0.0
         */
        public val Default: StepsStyles = StepsStyles(::defaultStepsStyle)
    }
}

/**
 * The key of the steps styles in the component styles of a theme, named `steps`.
 *
 * @since 1.0.0
 */
public val StepsStyleKey: StyleKey<StepsStyles> = StyleKey(name = "steps") { _ -> StepsStyles.Default }

/**
 * Returns the steps style of the current theme.
 *
 * @param size the size of the indicators and the texts.
 * @return the style that the [StepsStyles] registered under [StepsStyleKey] resolve.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun stepsStyle(size: StepsSize = StepsSize.Default): StepsStyle = StepsStyleKey.current.resolve(theme, size)
