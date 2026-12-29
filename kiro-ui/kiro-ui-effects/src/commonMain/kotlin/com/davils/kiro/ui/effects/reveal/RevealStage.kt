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

package com.davils.kiro.ui.effects.reveal

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.center
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asSkiaBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.toSize
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

internal class RevealStage(
    val content: GraphicsLayer,
    private val density: Density,
    private val layoutDirection: LayoutDirection,
    private var shown: Any?,
) {
    val covers: MutableList<RevealCover> = mutableStateListOf()

    var press: Offset? = null

    private val size: Size
        get() = content.size.toSize()

    fun change(key: Any?, origin: RevealOrigin, scope: CoroutineScope, animation: AnimationSpec<Float>?) {
        if (key == shown) return
        shown = key
        if (animation == null || size.isEmpty()) return
        val cover = RevealCover(picture = pictured(), origin = placeOf(origin))
        covers += cover
        scope.launch {
            val _ = cover.progress.animateTo(targetValue = 1f, animationSpec = animation)
            covers -= cover
        }
    }

    @Suppress("MissingUseCall")
    private fun pictured(): ImageBitmap {
        val picture = ImageBitmap(width = content.size.width, height = content.size.height)
        CanvasDrawScope().draw(
            density = density,
            layoutDirection = layoutDirection,
            canvas = Canvas(picture),
            size = size,
        ) { drawLayer(content) }
        val bitmap = picture.asSkiaBitmap()
        val _ = bitmap.setImmutable()
        return picture
    }

    private fun placeOf(origin: RevealOrigin): Offset = when (origin) {
        RevealOrigin.LastPress -> press ?: size.center
        is RevealOrigin.At -> Offset(x = origin.x * size.width, y = origin.y * size.height)
    }
}
