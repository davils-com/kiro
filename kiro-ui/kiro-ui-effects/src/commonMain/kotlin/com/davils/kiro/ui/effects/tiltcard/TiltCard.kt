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

package com.davils.kiro.ui.effects.tiltcard

import androidx.compose.animation.core.snap
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.input.pointer.pointerInput
import com.davils.kiro.ui.components.card.Card
import com.davils.kiro.ui.components.card.CardSize
import com.davils.kiro.ui.components.card.CardStyleKey
import com.davils.kiro.ui.components.primitive.interaction.isLeaving
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.motion.springOf
import com.davils.kiro.ui.effects.theme
import com.davils.kore.core.annotation.DavilsInternal

private const val TILT: Float = 10f
private const val PERSPECTIVE: Float = 12f

/**
 * A card that tilts in perspective towards the pointer and lays flat again when the pointer leaves; a part of its
 * content lifted with [TiltCardScope.lift] floats above it.
 *
 * The tilt only follows a pointer that hovers or presses; the content stays where a screen reader and the keyboard find
 * it. While the theme asks for reduced motion the card stays flat.
 *
 * @param modifier the modifier of the card.
 * @param style the card, the tilt and the motion.
 * @param content the content of the card.
 * @since 1.0.0
 */
@Composable
public fun TiltCard(
    modifier: Modifier = Modifier,
    style: TiltCardStyle = tiltCardStyle(),
    content: @Composable TiltCardScope.() -> Unit,
) {
    val scope = rememberCoroutineScope()
    val motion = remember(scope) { TiltMotion(scope) }
    val isReduced = theme.motion.isReduced
    val following = Modifier.pointerInput(motion, isReduced, style.settle) {
        if (!isReduced) followPointer(motion = motion, style = style)
    }
    LaunchedEffect(motion, isReduced) { if (isReduced) motion.settle(spec = snap()) }
    val tilted = Modifier.graphicsLayer {
        cameraDistance = style.perspective * density
        rotationX = -motion.y.value * style.tilt
        rotationY = motion.x.value * style.tilt
    }
    Card(modifier = modifier.then(following).then(tilted), style = style.card) {
        TiltCardScopeImpl(card = this, motion = motion).content()
    }
}

private suspend fun PointerInputScope.followPointer(motion: TiltMotion, style: TiltCardStyle) {
    awaitPointerEventScope {
        while (true) {
            val event = awaitPointerEvent()
            val change = event.changes.firstOrNull() ?: continue
            if (event.isLeaving()) motion.settle(spec = style.settle)
            if (!event.isLeaving()) motion.follow(position = change.position, size = size)
        }
    }
}

internal fun defaultTiltCardStyle(theme: Theme): TiltCardStyle {
    val cards = theme.components.resolve(CardStyleKey, theme)
    return TiltCardStyle(
        card = cards.resolve(theme = theme, size = CardSize.Default),
        tilt = TILT,
        perspective = PERSPECTIVE,
        settle = theme.motion.springOf(theme.motion.springs.spatial),
    )
}
