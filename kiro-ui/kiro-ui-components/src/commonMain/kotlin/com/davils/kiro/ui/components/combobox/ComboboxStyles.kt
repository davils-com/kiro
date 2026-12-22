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

package com.davils.kiro.ui.components.combobox

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.davils.kiro.ui.components.inputgroup.defaultInputGroupStyle
import com.davils.kiro.ui.components.menu.defaultMenuStyle
import com.davils.kiro.ui.components.primitive.inputTint
import com.davils.kiro.ui.components.select.SelectSize
import com.davils.kiro.ui.components.select.defaultSelectStyle
import com.davils.kiro.ui.components.texts.ComponentTexts
import com.davils.kiro.ui.components.theme
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.state.StateValue
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current
import com.davils.kiro.ui.core.typography.textStyleOf
import com.davils.kiro.ui.icons.lucide.ChevronsUpDown
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.Search

private const val SOFT: Float = 0.3f
private const val HALF: Float = 0.5f

/**
 * Resolves the [ComboboxStyle] of a [Combobox] for a theme.
 *
 * Register an implementation under [ComboboxStyleKey] in the components of a theme to change the style of every
 * combobox.
 *
 * @since 1.0.0
 */
public fun interface ComboboxStyles {
    /**
     * Returns the style of a combobox.
     *
     * @param theme the theme whose tokens the style follows.
     * @param size the size of the trigger.
     * @return the style of the combobox.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme, size: SelectSize): ComboboxStyle

    /**
     * Holds the default styles of a combobox.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default styles of a combobox, derived from the tokens of the theme and from the default styles of a
         * select, a menu and an input group.
         *
         * @since 1.0.0
         */
        public val Default: ComboboxStyles = ComboboxStyles(::defaultComboboxStyle)
    }
}

/**
 * Returns the style of a [Combobox], as the [ComboboxStyles] of the current theme resolve it.
 *
 * @param size the size of the trigger.
 * @return the style of the combobox.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun comboboxStyle(size: SelectSize = SelectSize.Default): ComboboxStyle =
    ComboboxStyleKey.current.resolve(theme, size)

internal fun defaultComboboxStyle(theme: Theme, size: SelectSize): ComboboxStyle {
    val search = defaultInputGroupStyle(theme)
    val soft = theme.inputTint(SOFT)
    return ComboboxStyle(
        trigger = defaultSelectStyle(theme = theme, size = size),
        triggerIcon = Lucide.ChevronsUpDown,
        minWidth = theme.spacing(steps = 50f),
        menu = defaultMenuStyle(theme).copy(gap = theme.spacing(steps = 2f)),
        search = search.copy(
            colors = search.colors.copy(
                container = StateValue(default = soft),
                border = search.colors.border.copy(default = soft),
            ),
        ),
        searchIcon = Lucide.Search,
        searchIconAlpha = HALF,
        searchPlaceholder = ComponentTexts.combobox.search.text(theme.formats),
        sideOffset = theme.spacing(steps = 1.5f),
        listMaxHeight = theme.spacing(steps = 60f),
        gap = theme.spacing(steps = 1f),
        emptyTextStyle = theme.textStyleOf(size = theme.typography.scale.sm),
        emptyColor = theme.colors.content.subtle,
        emptyPadding = theme.spacing(steps = 4f),
    )
}

/**
 * The key of the [ComboboxStyles] of a [Combobox] in the components of a theme; its default is
 * [ComboboxStyles.Default].
 *
 * @since 1.0.0
 */
public val ComboboxStyleKey: StyleKey<ComboboxStyles> = StyleKey(name = "combobox") { _ -> ComboboxStyles.Default }
