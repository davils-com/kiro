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

package com.davils.kiro.ui.motion.typewriter

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.absolutePadding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.motion.isShown

private val rtlLetters: List<CharRange> = listOf(
    '\u0590'..'\u08FF',
    '\uFB1D'..'\uFDFF',
    '\uFE70'..'\uFEFF',
)

/**
 * Types a [script] character by character, with a blinking caret, pauses and deletions, such as the phrases of a
 * welcome screen.
 *
 * The keystrokes vary a little in their rhythm, drawn from [seed] so that the same seed types the same way, and pause
 * after punctuation. Accessibility services read the whole phrase the text is typing, once, instead of every
 * character. While the theme asks for reduced motion, or [TypewriterStyle.isAnimated] is off, the text shows the
 * finished phrase at once: the last text of a script that ends, or the first phrase of one that repeats.
 *
 * ```kotlin
 * TypewriterText(script = typewriterCycle(phrases = listOf("Design.", "Build.", "Ship.")))
 * ```
 *
 * @param script what the text types.
 * @param modifier the modifier of the text.
 * @param style how the text looks and types.
 * @param seed the seed of the rhythm of the keystrokes.
 * @param onFinished called once when a script that does not repeat has played to its end.
 * @since 1.0.0
 */
@Composable
public fun TypewriterText(
    script: TypewriterScript,
    modifier: Modifier = Modifier,
    style: TypewriterStyle = typewriterStyle(),
    seed: Int = 0,
    onFinished: () -> Unit = {},
) {
    val timeline = remember(script, seed, style.timing) {
        lazy(LazyThreadSafetyMode.NONE) { timelineOf(script = script, style = style, seed = seed) }
    }
    val resting = remember(script) { lazy(LazyThreadSafetyMode.NONE) { stillOf(restingOf(script)) } }
    val isAnimated = style.isAnimated && !Theme.current.motion.isReduced
    val elapsed = remember(timeline) { mutableLongStateOf(0L) }
    val finished = rememberUpdatedState(onFinished)
    val run = remember(timeline) {
        TypewriterRun(timeline = timeline, isRepeating = script.isRepeating, elapsed = elapsed) { finished.value() }
    }
    val window = LocalWindowInfo.current
    var isVisible by remember { mutableStateOf(true) }
    LaunchedEffect(run, isAnimated, isVisible, style.speed, style.hasCaret) {
        if (!isAnimated) run.report()
        if (isAnimated && isVisible) run.play(speed = style.speed, isEndless = style.hasCaret)
    }
    val mark by remember(timeline, isAnimated) {
        val playing = timeline.takeIf { isAnimated }
        derivedStateOf { playing?.run { value.markOf(elapsed.longValue) } ?: resting.value }
    }
    val written = remember(mark) { mark.text }
    val target = remember(mark.goal) { mark.target }
    val layout = remember { mutableStateOf<TextLayoutResult?>(null) }
    val textStyle = style.textStyle.copy(color = style.color)
    val isRtl = isRtl(text = target, fallback = LocalLayoutDirection.current)
    val room = roomOf(reserve = style.caretGap + style.caretWidth, isRtl = isRtl)
    val placed = Modifier.onGloballyPositioned { coordinates ->
        isVisible = isShown(bounds = coordinates.boundsInWindow(), window = window.containerSize)
    }
    Box(modifier = modifier.then(placed).clearAndSetSemantics { text = AnnotatedString(target) }) {
        if (style.isSpaceReserved) {
            BasicText(text = target, modifier = room.drawWithContent {}, style = textStyle)
        }
        BasicText(
            text = written,
            modifier = Modifier
                .then(room)
                .drawWithContent {
                    drawContent()
                    val alpha = caretAlpha(
                        style = style,
                        timeline = timeline,
                        mark = mark,
                        isAnimated = isAnimated,
                        elapsed = elapsed.longValue,
                    )
                    drawCaret(
                        style = style,
                        layout = layout.value,
                        offset = written.length,
                        alpha = alpha,
                        isRtl = isRtl,
                    )
                },
            style = textStyle,
            onTextLayout = { result -> layout.value = result },
        )
    }
}

private val TypewriterStyle.timing: List<Any>
    get() = listOf(typeDelay, deleteDelay, jitter, hold, punctuation, punctuationDelay)

private fun stillOf(text: String): TypewriterMark {
    val whole = TypedText.Empty.plus(text)
    return TypewriterMark(at = 0L, written = whole, goal = TypingGoal(whole))
}

private fun TypewriterTimeline.markOf(elapsed: Long): TypewriterMark = markAt(positionOf(elapsed))

private fun caretAlpha(
    style: TypewriterStyle,
    timeline: Lazy<TypewriterTimeline>,
    mark: TypewriterMark,
    isAnimated: Boolean,
    elapsed: Long,
): Float {
    if (!style.hasCaret) return 0f
    return blinkingAlpha(style = style, timeline = timeline, mark = mark, isAnimated = isAnimated, elapsed = elapsed)
}

private fun blinkingAlpha(
    style: TypewriterStyle,
    timeline: Lazy<TypewriterTimeline>,
    mark: TypewriterMark,
    isAnimated: Boolean,
    elapsed: Long,
): Float {
    if (!isAnimated) return 1f
    return caretAlphaOf(
        sinceChange = timeline.value.positionOf(elapsed) - mark.at,
        period = style.caretPeriod.inWholeMilliseconds,
        fade = style.caretFade.inWholeMilliseconds,
        easing = style.caretEasing,
    )
}

private fun ContentDrawScope.drawCaret(
    style: TypewriterStyle,
    layout: TextLayoutResult?,
    offset: Int,
    alpha: Float,
    isRtl: Boolean,
) {
    if (layout == null || alpha <= 0f) return
    val cursor = layout.getCursorRect(offset.coerceAtMost(maximumValue = layout.layoutInput.text.length))
    val width = style.caretWidth.toPx()
    val height = cursor.height * style.caretHeight
    val left = caretLeftOf(cursor = cursor, gap = style.caretGap.toPx(), width = width, isRtl = isRtl)
    val outline = style.caretShape.createOutline(size = Size(width = width, height = height), layoutDirection, this)
    translate(left = left, top = cursor.top + (cursor.height - height) / 2f) {
        drawOutline(outline = outline, color = style.caretColor, alpha = alpha)
    }
}

private fun roomOf(reserve: Dp, isRtl: Boolean): Modifier {
    if (isRtl) return Modifier.absolutePadding(left = reserve)
    return Modifier.absolutePadding(right = reserve)
}

private fun isRtl(text: String, fallback: LayoutDirection): Boolean {
    val last = text.lastOrNull(Char::isLetter) ?: return fallback == LayoutDirection.Rtl
    return rtlLetters.any { range -> last in range }
}

private fun caretLeftOf(cursor: Rect, gap: Float, width: Float, isRtl: Boolean): Float {
    if (isRtl) return cursor.left - gap - width
    return cursor.left + gap
}
