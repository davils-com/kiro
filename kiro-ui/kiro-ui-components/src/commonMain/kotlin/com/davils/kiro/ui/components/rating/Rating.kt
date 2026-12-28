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

package com.davils.kiro.ui.components.rating

import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.LayoutDirection
import com.davils.kiro.ui.components.field.fieldControl
import com.davils.kiro.ui.components.primitive.interaction.focusOutline
import com.davils.kiro.ui.components.primitive.interaction.isChord
import com.davils.kiro.ui.components.primitive.textfield.disabledAlphaOf
import com.davils.kiro.ui.core.focus.focusAnchor
import com.davils.kiro.ui.core.state.pressableCursor
import com.davils.kiro.ui.icons.Icon
import com.davils.kiro.ui.icons.IconStyle
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

private const val DEFAULT_MAX: Int = 5

private val pointingTypes: Set<PointerEventType> = setOf(PointerEventType.Enter, PointerEventType.Move)

/**
 * A row of stars that takes a score.
 *
 * The stars are one control: it takes the focus once, the arrow keys change the score by one step, Home clears it and
 * End gives the highest. A click or a tap on a star gives its score, and with [isHalfAllowed] one on its first half
 * gives half a star. While the pointer is over the stars they show the score a click would give. Use [RatingDisplay]
 * to show a score that cannot be changed.
 *
 * @param value the score, from `0` for none to [max]; it is shown rounded to a step, and as `0` when it is no number.
 * @param onValueChange called with the new score when one is chosen.
 * @param modifier the modifier of the rating.
 * @param max the highest score, which is the number of stars; with `0` or less there is no star to choose.
 * @param isHalfAllowed whether half a star can be given.
 * @param isClearable whether choosing the current score again clears it to `0`.
 * @param enabled whether the score can be changed.
 * @param style the look and the spoken text of the rating; `ratingStyle(RatingSize.Lg)` gives another size.
 * @since 1.0.0
 */
@Composable
public fun Rating(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    max: Int = DEFAULT_MAX,
    isHalfAllowed: Boolean = false,
    isClearable: Boolean = true,
    enabled: Boolean = true,
    style: RatingStyle = ratingStyle(),
) {
    val scale = RatingScale(max = max, isHalfAllowed = isHalfAllowed)
    val score = scale.snapped(value)
    val preview = remember { mutableStateOf<Float?>(null) }
    val source = remember { MutableInteractionSource() }
    val isReversed = LocalLayoutDirection.current == LayoutDirection.Rtl
    val choose = rememberUpdatedState { target: Float ->
        onValueChange(scale.chosen(current = score, target = target, isClearable = isClearable))
    }
    val keys = Modifier.onKeyEvent { event ->
        val target = keyTarget(key = event.key, score = score, scale = scale, isReversed = isReversed)
            ?.takeIf { event.type == KeyEventType.KeyDown && !event.isChord }
        target?.let { next -> onValueChange(next) }
        target != null
    }
    val semantics = Modifier.semantics {
        val range = 0f..scale.max.toFloat()
        stateDescription = style.label(score, scale.max)
        progressBarRangeInfo = ProgressBarRangeInfo(current = score, range = range, steps = scale.steps)
        setProgress { target ->
            onValueChange(scale.snapped(target))
            true
        }
        if (!enabled) disabled()
    }
    val pointer = Modifier.pointerInput(max, isHalfAllowed, isReversed, style.size, style.gap, enabled) {
        val scoreAt = { x: Float ->
            val position = (this.size.width - x).takeIf { isReversed } ?: x
            scale.at(position = position, star = style.size.toPx(), gap = style.gap.toPx())
        }
        if (enabled) {
            coroutineScope {
                launch(start = CoroutineStart.UNDISPATCHED) { trackPreview(preview = preview, scoreAt = scoreAt) }
                detectTapGestures { position -> choose.value(scoreAt(position.x)) }
            }
        }
    }
    Stars(
        score = preview.value ?: score,
        max = max,
        style = style,
        modifier = modifier.then(
            Modifier
                .alpha(disabledAlphaOf(isDisabled = !enabled, alpha = style.disabledAlpha))
                .fieldControl()
                .then(semantics)
                .then(keys)
                .focusOutline(source = source, shape = style.focusShape)
                .pressableCursor(enabled = enabled)
                .focusAnchor()
                .focusable(enabled = enabled, interactionSource = source)
                .then(pointer),
        ),
    )
}

private suspend fun PointerInputScope.trackPreview(preview: MutableState<Float?>, scoreAt: (x: Float) -> Float) {
    try {
        awaitPointerEventScope {
            while (true) {
                val event = awaitPointerEvent()
                val change = event.changes.first()
                val isPointing = event.type in pointingTypes && change.type != PointerType.Touch
                preview.value = scoreAt(change.position.x).takeIf { isPointing }
            }
        }
    } finally {
        preview.value = null
    }
}

/**
 * A row of stars that shows a score and cannot be changed, such as the average of the reviews of a product.
 *
 * It is one picture to a screen reader, named by the score, and takes no focus.
 *
 * @param value the score, from `0` to [max]; fractions fill a star in part.
 * @param modifier the modifier of the rating.
 * @param max the highest score, which is the number of stars.
 * @param style the look and the spoken text of the rating; `ratingStyle(RatingSize.Sm)` gives another size.
 * @since 1.0.0
 */
@Composable
public fun RatingDisplay(
    value: Float,
    modifier: Modifier = Modifier,
    max: Int = DEFAULT_MAX,
    style: RatingStyle = ratingStyle(),
) {
    val score = RatingScale(max = max, isHalfAllowed = true).limited(value)
    val described = Modifier.clearAndSetSemantics {
        contentDescription = style.label(score, max)
        role = Role.Image
    }
    Stars(score = score, max = max, style = style, modifier = modifier.then(described))
}

@Composable
private fun Stars(score: Float, max: Int, style: RatingStyle, modifier: Modifier) {
    val isReversed = LocalLayoutDirection.current == LayoutDirection.Rtl
    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(style.gap)) {
        repeat(max) { index ->
            val fill = (score - index).coerceIn(minimumValue = 0f, maximumValue = 1f)
            Box {
                Icon(
                    icon = style.icon,
                    contentDescription = null,
                    style = IconStyle(size = style.size, color = style.emptyColor),
                )
                val given = Modifier.drawWithContent {
                    val hidden = size.width * (1f - fill)
                    clipRect(
                        left = hidden.takeIf { isReversed } ?: 0f,
                        right = size.width - (hidden.takeUnless { isReversed } ?: 0f),
                    ) { this@drawWithContent.drawContent() }
                }
                Icon(
                    icon = style.filledIcon,
                    contentDescription = null,
                    modifier = given,
                    style = IconStyle(size = style.size, color = style.filledColor),
                )
                Icon(
                    icon = style.icon,
                    contentDescription = null,
                    modifier = given,
                    style = IconStyle(size = style.size, color = style.filledOutlineColor),
                )
            }
        }
    }
}

private fun keyTarget(key: Key, score: Float, scale: RatingScale, isReversed: Boolean): Float? {
    val forward = scale.snapped(score + scale.step)
    val backward = scale.snapped(score - scale.step)
    val targets = mapOf(
        Key.DirectionUp to forward,
        Key.DirectionDown to backward,
        Key.DirectionRight to (backward.takeIf { isReversed } ?: forward),
        Key.DirectionLeft to (forward.takeIf { isReversed } ?: backward),
        Key.MoveHome to 0f,
        Key.MoveEnd to scale.max.toFloat(),
    )
    return targets[key]
}
