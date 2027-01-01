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

@file:OptIn(DavilsInternal::class)

package com.davils.kiro.ui.window.splash

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.FrameWindowScope
import androidx.compose.ui.window.WindowPosition
import androidx.compose.ui.window.rememberWindowState
import com.davils.kiro.ui.components.primitive.surface.surface
import com.davils.kiro.ui.core.accessibility.LocalAccessibilityPreferences
import com.davils.kiro.ui.core.accessibility.ZoomedWithText
import com.davils.kiro.ui.core.motion.tweenOf
import com.davils.kiro.ui.core.translation.FormatsProvider
import com.davils.kiro.ui.core.translation.LocalFormats
import com.davils.kiro.ui.window.WindowOptions
import com.davils.kiro.ui.window.WindowTheme
import com.davils.kiro.ui.window.host.LocalWindowHost
import com.davils.kiro.ui.window.host.WindowSpec
import com.davils.kiro.ui.window.theme
import com.davils.kore.core.annotation.DavilsInternal

private const val MAX_ZOOM: Float = 2f

/**
 * Opens the window of a splash screen: without a frame, fixed in size, in the center of the primary screen, with
 * rounded corners and a border from its [style]. When the colors of the theme change while it is open, such as once
 * the settings of the application were read, the new look fades in over the old one.
 *
 * Once the window drew its first frame, it closes the splash image that the Java runtime shows for the
 * `-splash:` option, so the image hands over to the window without a gap.
 *
 * @param onCloseRequest called when the user or the operating system asks to close the window.
 * @param title the title of the window, which the task bar shows.
 * @param icon the icon of the window, or `null` for the icon of the application.
 * @param style how the window looks.
 * @param size the size the window opens with; with [SplashScaling.Live] it grows with its content while the texts are
 *   scaled, up to twice, and with the scale of the interface.
 * @param scaling whether the window grows with the texts and the interface.
 * @param isAlwaysOnTop whether the window stays above the windows of every application while it is open.
 * @param content the splash screen, such as a [com.davils.kiro.ui.window.splash.split.SplitSplash].
 * @since 1.0.0
 */
@Composable
public fun SplashWindow(
    onCloseRequest: () -> Unit,
    title: String,
    icon: Painter? = null,
    style: SplashWindowStyle = splashWindowStyle(),
    size: DpSize = style.size,
    scaling: SplashScaling = SplashScaling.Live,
    isAlwaysOnTop: Boolean = false,
    content: @Composable FrameWindowScope.() -> Unit,
) {
    val current = theme
    val native = LocalNativeSplash.current
    val zoomed = size * zoomOf(scaling)
    val state = rememberWindowState(position = WindowPosition(Alignment.Center), size = zoomed)
    LaunchedEffect(state, zoomed) {
        if (state.size != zoomed) {
            state.size = zoomed
            state.position = WindowPosition(Alignment.Center)
        }
    }
    val host = LocalWindowHost.current
    val shown = style.takeIf { host.isTransparencySupported } ?: style.copy(cornerRadius = 0.dp)
    val spec = WindowSpec(
        onCloseRequest = onCloseRequest,
        state = state,
        title = title,
        options = WindowOptions(icon = icon, isAlwaysOnTop = isAlwaysOnTop),
        isUndecorated = true,
        isTransparent = shown.cornerRadius > 0.dp,
        isResizable = false,
    )
    host.Open(spec) { _ ->
        val scope = this
        LaunchedEffect(native) {
            withFrameNanos { _ -> }
            native.close()
        }
        FormatsProvider(formats = LocalFormats.current) {
            Morphed(look = SplashThemeLook(theme = current, style = shown)) { look ->
                Scaled(scaling) {
                    WindowTheme(theme = look.theme) {
                        SplashFrame(style = look.style) { ZoomedWithText(maximum = MAX_ZOOM) { scope.content() } }
                    }
                }
            }
        }
    }
}

@Composable
@ReadOnlyComposable
private fun zoomOf(scaling: SplashScaling): Float {
    if (scaling == SplashScaling.Fixed) return 1f
    val preferences = LocalAccessibilityPreferences.current
    val scale = LocalDensity.current.fontScale * preferences.textScale
    return scale.coerceIn(minimumValue = 1f, maximumValue = MAX_ZOOM) * preferences.interfaceScale
}

@Composable
private fun Scaled(scaling: SplashScaling, content: @Composable () -> Unit) {
    if (scaling == SplashScaling.Live) return content()
    val density = LocalDensity.current
    val preferences = LocalAccessibilityPreferences.current
    CompositionLocalProvider(
        LocalAccessibilityPreferences provides preferences.copy(textScale = 1f, interfaceScale = 1f),
        LocalDensity provides Density(density = density.density, fontScale = 1f),
        content = content,
    )
}

@Composable
private fun Morphed(look: SplashThemeLook, content: @Composable (SplashThemeLook) -> Unit) {
    val duration = look.theme.motion.durations.long
    val fade = look.theme.tweenOf<Float>(duration)
    AnimatedContent(
        targetState = look,
        transitionSpec = { fadeIn(fade) togetherWith ExitTransition.KeepUntilTransitionsFinished using null },
        contentKey = { shown -> shown.theme.colors },
    ) { shown -> content(shown) }
}

@Composable
private fun SplashFrame(style: SplashWindowStyle, content: @Composable () -> Unit) {
    val shape = RoundedCornerShape(style.cornerRadius)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(shape)
            .surface(shape = shape, color = style.background, border = style.border),
    ) { content() }
}
