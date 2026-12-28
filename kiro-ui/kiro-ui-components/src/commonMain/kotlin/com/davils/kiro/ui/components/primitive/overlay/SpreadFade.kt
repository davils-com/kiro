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

package com.davils.kiro.ui.components.primitive.overlay

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas

internal fun Modifier.spreadFade(alpha: () -> Float): Modifier = drawWithContent {
    val shown = alpha().coerceIn(minimumValue = 0f, maximumValue = 1f)
    if (shown == 1f) drawContent()
    if (shown > 0f && shown < 1f) drawFaded(shown)
}

private fun ContentDrawScope.drawFaded(shown: Float) {
    val paint = Paint()
    paint.alpha = shown
    val whole = Rect(left = 0f, top = 0f, right = size.width, bottom = size.height)
    drawIntoCanvas { canvas ->
        canvas.saveLayer(whole.inflate(size.maxDimension), paint)
        drawContent()
        canvas.restore()
    }
}
