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

package com.davils.kiro.ui.media.qrcode

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import com.davils.kiro.ui.components.primitive.surface.surface
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.content.LocalContentColor
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.media.texts.MediaTexts
import kotlin.math.floor

private const val QUIET_ZONE: Int = 4
private const val CENTER_SIZE: Float = 0.22f

/**
 * Draws the QR code of a text, such as an address, encoded in this module in byte mode at the smallest version that
 * holds it.
 *
 * The code is one picture to a screen reader, named by the label of the style with the text it holds. The center slot
 * covers the modules below it and draws in the color of the modules; give such a code [QrErrorCorrection.High] so
 * that it can still be read.
 *
 * Every module covers the same number of whole pixels. A long text needs more modules, at most 185 in a row with a
 * quiet zone of four, and the code grows beyond the size of the style before a module falls below one pixel. In a place
 * that is smaller than that, the code stays within the place and can no longer be read. A camera needs several pixels
 * for a module, so give a long text more room or keep it short.
 *
 * @param text the text the code holds, encoded as UTF-8.
 * @param modifier the modifier of the code; a size here replaces the size of the style.
 * @param errorCorrection how much of the code may be lost while it can still be read.
 * @param style the look and the label of the code.
 * @param center the content in the middle of the code, such as a logo, or `null` for none.
 * @throws IllegalArgumentException if the text is too long for a code of version 40 at [errorCorrection].
 * @since 1.0.0
 */
@Composable
public fun QrCode(
    text: String,
    modifier: Modifier = Modifier,
    errorCorrection: QrErrorCorrection = QrErrorCorrection.Medium,
    style: QrCodeStyle = qrCodeStyle(),
    center: (@Composable BoxScope.() -> Unit)? = null,
) {
    val matrix = remember(key1 = text, key2 = errorCorrection) {
        QrEncoder.encode(text = text, level = errorCorrection)
    }
    val label = style.label(text)
    val smallest = with(LocalDensity.current) { matrix.widthIn(style).toDp() }
    val code = Modifier
        .size(maxOf(a = style.size, b = smallest))
        .surface(shape = style.shape, color = style.container, border = style.border)
        .then(modulesOf(matrix = matrix, style = style))
        .clearAndSetSemantics {
            contentDescription = label
            role = Role.Image
        }
    Box(modifier = modifier.then(code), contentAlignment = Alignment.Center) {
        center?.let { content ->
            val slot = Modifier
                .fillMaxSize(style.centerSize)
                .surface(shape = style.centerShape, color = style.centerContainer)
                .padding(style.centerPadding)
            CompositionLocalProvider(LocalContentColor provides style.moduleColor) {
                Box(modifier = slot, contentAlignment = Alignment.Center, content = content)
            }
        }
    }
}

private fun QrMatrix.widthIn(style: QrCodeStyle): Int = size + style.quietZone * 2

private fun modulesOf(matrix: QrMatrix, style: QrCodeStyle): Modifier = Modifier.drawWithCache {
    val count = matrix.widthIn(style)
    val share = size.minDimension / count
    val module = floor(share).takeIf { whole -> whole >= 1f } ?: share
    val left = floor((size.width - module * count) / 2f) + module * style.quietZone
    val top = floor((size.height - module * count) / 2f) + module * style.quietZone
    val radius = CornerRadius(module * style.moduleRadius)
    val path = Path()
    for (y in 0 until matrix.size) {
        for (x in 0 until matrix.size) {
            if (!matrix[x, y]) continue
            val start = left + x * module
            val edge = top + y * module
            val square = RoundRect(
                left = start,
                top = edge,
                right = start + module,
                bottom = edge + module,
                cornerRadius = radius,
            )
            path.addRoundRect(square)
        }
    }
    onDrawBehind { drawPath(path = path, color = style.moduleColor) }
}

internal fun defaultQrCodeStyle(theme: Theme): QrCodeStyle {
    val themed = themedQrCodeStyle(theme)
    val tones = listOf(themed.container, themed.moduleColor).sortedBy(Color::luminance)
    return themed.copy(container = tones.last(), moduleColor = tones.first(), centerContainer = tones.last())
}

internal fun themedQrCodeStyle(theme: Theme): QrCodeStyle {
    val colors = theme.colors
    return QrCodeStyle(
        size = theme.spacing(steps = 40f),
        quietZone = QUIET_ZONE,
        shape = theme.radii.shape(theme.radii.md),
        container = colors.surface.canvas,
        border = Border(width = theme.borders.thin, color = colors.stroke.default),
        moduleColor = colors.content.strong,
        moduleRadius = 0f,
        centerSize = CENTER_SIZE,
        centerShape = theme.radii.shape(theme.radii.sm),
        centerContainer = colors.surface.canvas,
        centerPadding = theme.spacing(steps = 1f),
        label = { content -> MediaTexts.qrCode.label(content = content).text(theme.formats) },
    )
}
