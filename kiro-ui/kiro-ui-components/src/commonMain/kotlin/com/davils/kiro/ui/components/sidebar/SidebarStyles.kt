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

package com.davils.kiro.ui.components.sidebar

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.text.font.FontWeight
import com.davils.kiro.ui.components.resizable.ResizableStyleKey
import com.davils.kiro.ui.components.texts.ComponentTexts
import com.davils.kiro.ui.components.theme
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.accessibility.disabledAlpha
import com.davils.kiro.ui.core.motion.sizeTransition
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current
import com.davils.kiro.ui.core.typography.textStyleOf
import com.davils.kiro.ui.icons.lucide.ChevronRight
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.PanelLeft

private const val LABEL_ALPHA: Float = 0.7f

/**
 * Resolves the [SidebarStyle] of a [Sidebar] and its parts for a theme.
 *
 * Register an implementation under [SidebarStyleKey] in the components of a theme to change the style of every
 * sidebar.
 *
 * @since 1.0.0
 */
public fun interface SidebarStyles {
    /**
     * Returns the style of a sidebar.
     *
     * @param theme the theme whose tokens the style follows.
     * @return the style of the sidebar.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme): SidebarStyle

    /**
     * Holds the default styles of a sidebar.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default styles of a sidebar, derived from the sidebar colors, the radii, the shadows and the typography
         * of the theme.
         *
         * @since 1.0.0
         */
        public val Default: SidebarStyles = SidebarStyles(::defaultSidebarStyle)
    }
}

/**
 * The key of the [SidebarStyles] of a [Sidebar] in the components of a theme; its default is
 * [SidebarStyles.Default].
 *
 * @since 1.0.0
 */
public val SidebarStyleKey: StyleKey<SidebarStyles> = StyleKey(name = "sidebar") { _ -> SidebarStyles.Default }

/**
 * Returns the style of a [Sidebar] and its parts, as the [SidebarStyles] of the current theme resolve it.
 *
 * @return the style of the sidebar.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun sidebarStyle(): SidebarStyle = SidebarStyleKey.current.resolve(theme)

internal fun defaultSidebarStyle(theme: Theme): SidebarStyle {
    val colors = theme.colors
    val scale = theme.typography.scale
    val inset = theme.spacing(steps = 2f)
    val dividers = theme.components.resolve(ResizableStyleKey, theme)
    return SidebarStyle(
        width = theme.spacing(steps = 64f),
        iconWidth = theme.spacing(steps = 12f),
        minWidth = theme.spacing(steps = 48f),
        maxWidth = theme.spacing(steps = 128f),
        container = colors.surface.raised,
        content = colors.content.strong,
        border = colors.stroke.default,
        accent = colors.fill.hover,
        accentContent = colors.content.strong,
        ring = colors.stroke.focus,
        background = colors.surface.canvas,
        floatingPadding = inset,
        floatingShape = RoundedCornerShape(theme.radii.lg),
        insetShape = RoundedCornerShape(theme.radii.xl),
        shadow = theme.shadows.sm,
        section = inset,
        labelHeight = theme.sizes.md.height,
        labelStyle = theme.textStyleOf(size = scale.xs, weight = FontWeight.Medium),
        labelColor = colors.content.strong.copy(alpha = LABEL_ALPHA),
        buttonShape = RoundedCornerShape(theme.radii.md),
        buttonPadding = inset,
        buttonGap = inset,
        textStyle = theme.textStyleOf(size = scale.sm),
        smallTextStyle = theme.textStyleOf(size = scale.xs),
        iconSize = theme.sizes.md.icon,
        actionSize = theme.spacing(steps = 5f),
        badgeStyle = theme.textStyleOf(size = scale.xs, weight = FontWeight.Medium),
        subIndent = theme.spacing(steps = 3.5f),
        subPadding = theme.spacing(steps = 2.5f),
        subGap = theme.spacing(steps = 1f),
        subHeight = theme.sizes.sm.height,
        triggerIcon = Lucide.PanelLeft,
        toggleLabel = ComponentTexts.sidebar.toggle.text(theme.formats),
        railWidth = theme.spacing(steps = 6f),
        handle = dividers.resolve(theme),
        resizeLabel = ComponentTexts.sidebar.resize.text(theme.formats),
        widthAnimation = theme.sizeTransition(),
        chevron = Lucide.ChevronRight,
        brandSize = theme.spacing(steps = 8f),
        brandShape = RoundedCornerShape(theme.radii.lg),
        brandContainer = colors.accent.solid,
        brandContent = colors.accent.onSolid,
        brandTitleStyle = theme.textStyleOf(size = scale.sm, weight = FontWeight.SemiBold),
        brandSubtitleStyle = theme.textStyleOf(size = scale.xs),
        brandSubtitleColor = colors.content.strong.copy(alpha = LABEL_ALPHA),
        disabledAlpha = theme.disabledAlpha,
    )
}
