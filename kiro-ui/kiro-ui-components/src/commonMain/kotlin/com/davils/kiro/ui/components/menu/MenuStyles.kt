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

package com.davils.kiro.ui.components.menu

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import com.davils.kiro.ui.components.primitive.darkAware
import com.davils.kiro.ui.components.primitive.disabledAlpha
import com.davils.kiro.ui.components.primitive.overlay.popoverPanel
import com.davils.kiro.ui.components.primitive.textStyleOf
import com.davils.kiro.ui.components.primitive.tintedDestructive
import com.davils.kiro.ui.components.theme
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current
import com.davils.kiro.ui.icons.lucide.Check
import com.davils.kiro.ui.icons.lucide.ChevronRight
import com.davils.kiro.ui.icons.lucide.Lucide
import kotlin.time.Duration.Companion.milliseconds

private const val DESTRUCTIVE_LIGHT: Float = 0.1f
private const val DESTRUCTIVE_DARK: Float = 0.2f
private const val WIDEST_TRACKING: Float = 0.1f

private const val SUB_OPEN_MILLIS: Int = 100
private const val SUB_CLOSE_MILLIS: Int = 300

/**
 * Derives the [MenuStyle] of a menu from the tokens of a theme.
 *
 * The components of a theme hold one under each key of this type; override a key in the components of a theme to change
 * the style of every menu that reads it.
 *
 * @since 1.0.0
 */
public fun interface MenuStyles {
    /**
     * Returns the style of a menu for the tokens of a theme.
     *
     * @param theme the theme whose tokens the style follows.
     * @return the style.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme): MenuStyle

    /**
     * Holds the [MenuStyles] that Kiro ships.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default styles of a menu, derived only from the tokens of the theme.
         *
         * @since 1.0.0
         */
        public val Default: MenuStyles = MenuStyles(::defaultMenuStyle)
    }
}

/**
 * The key of the styles of a menu in the components of a theme, named `menu`; its default is [MenuStyles.Default].
 *
 * @since 1.0.0
 */
public val MenuStyleKey: StyleKey<MenuStyles> = StyleKey(name = "menu") { _ -> MenuStyles.Default }

/**
 * Returns the style of a menu in the theme of the composition, resolved through the styles that the components of the
 * theme hold under [MenuStyleKey].
 *
 * @return the style.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun menuStyle(): MenuStyle = MenuStyleKey.current.resolve(theme)

internal fun defaultMenuStyle(theme: Theme): MenuStyle {
    val colors = theme.colors
    val scale = theme.typography.scale
    val control = theme.sizes.md
    val panel = theme.popoverPanel(padding = theme.spacing(steps = 1f))
    return MenuStyle(
        panel = panel,
        subPanel = panel.copy(shadow = theme.shadows.lg),
        minWidth = theme.spacing(steps = 32f),
        subMinWidth = theme.spacing(steps = 24f),
        itemShape = RoundedCornerShape(theme.radii.md),
        itemHorizontalPadding = theme.spacing(steps = 1.5f),
        itemVerticalPadding = theme.spacing(steps = 1f),
        insetPadding = theme.spacing(steps = 7f),
        indicatorPadding = theme.spacing(steps = 8f),
        indicatorEnd = theme.spacing(steps = 2f),
        gap = control.gap,
        textStyle = theme.textStyleOf(size = scale.sm),
        iconSize = control.icon,
        highlight = colors.fill.hover,
        highlightContent = colors.content.strong,
        destructive = theme.tintedDestructive(),
        destructiveHighlight = colors.status.critical.content.copy(
            alpha = theme.darkAware(light = DESTRUCTIVE_LIGHT, dark = DESTRUCTIVE_DARK),
        ),
        labelStyle = theme.textStyleOf(size = scale.xs, weight = FontWeight.Medium),
        labelColor = colors.content.subtle,
        separatorColor = colors.stroke.default,
        separatorSpacing = theme.spacing(steps = 1f),
        shortcutStyle = theme.textStyleOf(size = scale.xs).copy(letterSpacing = WIDEST_TRACKING.em),
        shortcutColor = colors.content.subtle,
        checkIcon = Lucide.Check,
        subIcon = Lucide.ChevronRight,
        subOpenDelay = SUB_OPEN_MILLIS.milliseconds,
        subCloseDelay = SUB_CLOSE_MILLIS.milliseconds,
        disabledAlpha = theme.disabledAlpha,
    )
}
