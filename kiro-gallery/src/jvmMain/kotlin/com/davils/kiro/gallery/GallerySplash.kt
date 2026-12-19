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

package com.davils.kiro.gallery

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import com.davils.kiro.application.addon.desktop.splash.SplashStart
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.window.splash.SplashWindowStyle
import com.davils.kiro.ui.window.splash.splashWindowStyle
import com.davils.kiro.ui.window.splash.split.SplitSplash
import com.davils.kiro.ui.window.splash.split.SplitSplashStyle
import com.davils.kiro.ui.window.splash.split.splitSplashStyle

private val SPLASH_SIZE: DpSize = DpSize(width = 640.dp, height = 400.dp)

@Composable
internal fun GallerySplash(start: SplashStart) {
    SplitSplash(splash = start.splash, onClose = start.onClose, style = compactSplashStyle())
}

@Composable
@ReadOnlyComposable
internal fun gallerySplashWindowStyle(): SplashWindowStyle = splashWindowStyle().copy(size = SPLASH_SIZE)

@Composable
@ReadOnlyComposable
private fun compactSplashStyle(): SplitSplashStyle {
    val style = splitSplashStyle()
    val theme = Theme.current
    val spacing = theme.spacing
    val heading = theme.typography.scale.xl2
    val name = style.nameStyle.copy(fontSize = heading.fontSize, lineHeight = heading.lineHeight)
    return style.copy(
        size = SPLASH_SIZE,
        padding = spacing(steps = 7f),
        gap = spacing(steps = 4f),
        headerGap = spacing(steps = 3f),
        titleGap = spacing(steps = 1.5f),
        logoSize = spacing(steps = 11f),
        nameStyle = name,
        editionStyle = name,
        subtitleStyle = style.stepStyle,
        vendorGap = spacing(steps = 2f),
        vendorLogoSize = spacing(steps = 6f),
    )
}
