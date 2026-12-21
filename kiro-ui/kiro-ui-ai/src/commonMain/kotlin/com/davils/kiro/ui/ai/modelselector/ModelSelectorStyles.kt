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

package com.davils.kiro.ui.ai.modelselector

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current

/**
 * Resolves the [ModelSelectorStyle] of a [ModelSelector] for a theme.
 *
 * Register your own under [ModelSelectorStyleKey] in the component styles of a theme to change every model selector.
 *
 * @since 1.0.0
 */
public fun interface ModelSelectorStyles {
    /**
     * Returns the style of a model selector.
     *
     * @param theme the theme whose tokens the style follows.
     * @return the style of a model selector.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme): ModelSelectorStyle

    /**
     * Holds the default model selector styles.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default model selector styles: the dialog and the search field of the theme, rows in the sizes of the
         * theme with the hover fill as highlight and the check of Lucide, named in the language of the theme.
         *
         * @since 1.0.0
         */
        public val Default: ModelSelectorStyles = ModelSelectorStyles(::defaultModelSelectorStyle)
    }
}

/**
 * The key of the model selector styles in the component styles of a theme, named `model-selector`.
 *
 * @since 1.0.0
 */
public val ModelSelectorStyleKey: StyleKey<ModelSelectorStyles> = StyleKey(
    name = "model-selector",
) { _ -> ModelSelectorStyles.Default }

/**
 * Returns the model selector style of the current theme.
 *
 * @return the style that the [ModelSelectorStyles] registered under [ModelSelectorStyleKey] resolve.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun modelSelectorStyle(): ModelSelectorStyle = ModelSelectorStyleKey.current.resolve(Theme.current)
