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

package com.davils.kiro.ui.math.formula

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current
import com.davils.kiro.ui.core.typography.textStyleOf
import com.davils.kiro.ui.math.texts.MathTexts
import com.davils.kiro.ui.math.theme

/**
 * Resolves the [FormulaStyle] of a [Formula] for a theme.
 *
 * Register your own under [FormulaStyleKey] in the component styles of a theme to change every formula.
 *
 * @since 1.0.0
 */
public fun interface FormulaStyles {
    /**
     * Returns the style of a formula.
     *
     * @param theme the theme whose tokens the style follows.
     * @return the style of a formula.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme): FormulaStyle

    /**
     * Holds the default styles of a formula.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default styles of a formula: the size and the color of the text of the theme.
         *
         * @since 1.0.0
         */
        public val Default: FormulaStyles = FormulaStyles(::defaultFormulaStyle)
    }
}

/**
 * The key of the formula styles in the component styles of a theme, named `formula`.
 *
 * @since 1.0.0
 */
public val FormulaStyleKey: StyleKey<FormulaStyles> = StyleKey(name = "formula") { _ -> FormulaStyles.Default }

/**
 * Returns the formula style of the current theme.
 *
 * @return the style that the [FormulaStyles] registered under [FormulaStyleKey] resolve.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun formulaStyle(): FormulaStyle = FormulaStyleKey.current.resolve(theme)

private fun defaultFormulaStyle(theme: Theme): FormulaStyle {
    val scale = theme.typography.scale
    val color = theme.colors.content.default
    return FormulaStyle(
        color = color,
        textStyle = theme.textStyleOf(size = scale.base),
        sourceStyle = theme.textStyleOf(size = scale.sm, family = theme.typography.families.mono).copy(color = color),
        label = MathTexts.formula.label.text(theme.formats),
    )
}
