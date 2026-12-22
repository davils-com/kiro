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

package com.davils.kiro.ui.components.toast

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.text.font.FontWeight
import com.davils.kiro.ui.components.texts.ComponentTexts
import com.davils.kiro.ui.components.theme
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.elevation.BoxShadow
import com.davils.kiro.ui.core.elevation.ShadowLayer
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.core.style.StyleKey
import com.davils.kiro.ui.core.style.current
import com.davils.kiro.ui.core.typography.textStyleOf
import com.davils.kiro.ui.icons.lucide.CircleCheck
import com.davils.kiro.ui.icons.lucide.Info
import com.davils.kiro.ui.icons.lucide.LoaderCircle
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.OctagonX
import com.davils.kiro.ui.icons.lucide.TriangleExclamationPoint
import com.davils.kiro.ui.icons.lucide.X
import kotlin.time.Duration.Companion.milliseconds

private const val SHADOW_ALPHA: Float = 0.1f
private const val SPIN_MILLIS: Int = 1000
private const val SWEEP_MILLIS: Int = 1200
private const val SWIPE_RESISTANCE: Float = 0.15f
private const val SCALE_STEP: Float = 0.05f
private const val VISIBLE: Int = 3
private const val TICK_MILLIS: Int = 100
private const val TIMER_ALPHA: Float = 0.2f
private const val SWIPE_THRESHOLD: Float = 0.45f

/**
 * Derives the [ToastStyle] from the tokens of a theme.
 *
 * Register an implementation for [ToastStyleKey] in the components of a theme to change the style of every toaster.
 *
 * @since 1.0.0
 */
public fun interface ToastStyles {
    /**
     * Returns the style of the toasts under a theme.
     *
     * @param theme the theme whose tokens the style follows.
     * @return the style of the toasts.
     * @since 1.0.0
     */
    public fun resolve(theme: Theme): ToastStyle

    /**
     * Holds the default toast styles.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The default toast styles, derived from the colors, the radii and the typography of a theme, with icons of
         * Lucide.
         *
         * @since 1.0.0
         */
        public val Default: ToastStyles = ToastStyles(::defaultToastStyle)
    }
}

/**
 * The key of the toast styles in the components of a theme; its default is [ToastStyles.Default].
 *
 * @since 1.0.0
 */
public val ToastStyleKey: StyleKey<ToastStyles> = StyleKey(name = "toast") { _ -> ToastStyles.Default }

/**
 * Returns the toast style of the current theme, with the overrides of the theme for [ToastStyleKey].
 *
 * @return the style of the toasts.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun toastStyle(): ToastStyle = ToastStyleKey.current.resolve(theme)

internal fun defaultToastStyle(theme: Theme): ToastStyle {
    val colors = theme.colors
    val scale = theme.typography.scale
    val stackGap = theme.spacing(steps = 3.5f)
    return ToastStyle(
        width = theme.spacing(steps = 89f),
        padding = theme.spacing(steps = 4f),
        gap = theme.spacing(steps = 1.5f),
        container = colors.surface.overlay,
        content = colors.content.strong,
        border = Border(width = theme.borders.thin, color = colors.stroke.default),
        shape = RoundedCornerShape(theme.radii.lg),
        shadow = shadowOf(theme = theme),
        titleStyle = theme.textStyleOf(size = scale.sm, weight = FontWeight.Medium),
        descriptionStyle = theme.textStyleOf(size = scale.sm),
        iconSize = theme.sizes.md.icon,
        icons = mapOf(
            ToastType.Success to Lucide.CircleCheck,
            ToastType.Info to Lucide.Info,
            ToastType.Warning to Lucide.TriangleExclamationPoint,
            ToastType.Error to Lucide.OctagonX,
            ToastType.Loading to Lucide.LoaderCircle,
        ),
        action = actionStyleOf(theme = theme),
        edgeOffset = theme.spacing(steps = 6f),
        expandedGap = stackGap,
        stackGap = stackGap,
        scaleStep = SCALE_STEP,
        visibleCount = VISIBLE,
        tick = TICK_MILLIS.milliseconds,
        statuses = mapOf(
            ToastType.Success to colors.status.success,
            ToastType.Info to colors.status.info,
            ToastType.Warning to colors.status.warning,
            ToastType.Error to colors.status.critical,
        ),
        closeIcon = Lucide.X,
        closeLabel = ComponentTexts.toast.close.text(theme.formats),
        closeSize = theme.spacing(steps = 5f),
        progressHeight = theme.spacing(steps = 1f),
        progressTrack = colors.fill.soft,
        progressColor = colors.accent.solid,
        timerHeight = theme.spacing(steps = 0.5f),
        timerColor = colors.content.strong.copy(alpha = TIMER_ALPHA),
        swipeThreshold = SWIPE_THRESHOLD,
        closeIconSize = theme.sizes.xs.icon,
        closeInset = theme.spacing(steps = 1f),
        spinDuration = SPIN_MILLIS.milliseconds,
        sweepDuration = SWEEP_MILLIS.milliseconds,
        swipeResistance = SWIPE_RESISTANCE,
        flingVelocity = theme.spacing(steps = 300f),
    )
}

private fun shadowOf(theme: Theme): BoxShadow {
    val layer = ShadowLayer(
        offsetY = theme.spacing(steps = 1f),
        blur = theme.spacing(steps = 3f),
        color = theme.colors.shadow.copy(alpha = SHADOW_ALPHA),
    )
    return BoxShadow(listOf(layer))
}

private fun actionStyleOf(theme: Theme): ToastActionStyle {
    val control = theme.sizes.xs
    return ToastActionStyle(
        height = control.height,
        horizontalPadding = control.padding,
        shape = RoundedCornerShape(theme.radii.xs),
        textStyle = theme.textStyleOf(size = theme.typography.scale.xs, weight = FontWeight.Medium),
        container = theme.colors.content.strong,
        content = theme.colors.surface.overlay,
    )
}
