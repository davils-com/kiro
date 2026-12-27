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

import com.davils.kiro.ui.motion.glyphLength
import com.davils.kiro.ui.motion.noise.rangeOf
import kotlin.time.Duration

internal class TimelineWriter(private val style: TypewriterStyle, private val seed: Int, first: String) {
    private var text: TypedText = TypedText.Empty
    private var goal: TypingGoal = TypingGoal(TypedText.Empty.plus(first))

    private val written: MutableList<TypewriterMark> =
        mutableListOf(TypewriterMark(at = 0L, written = text, goal = goal))
    private var keystrokes: Int = 0
    private var previous: Char? = null

    var elapsed: Long = 0L
        private set

    val marks: List<TypewriterMark> get() = written.toList()

    fun play(step: TypewriterStep) {
        when (step) {
            is TypeStep -> type(step.text)
            is PauseStep -> advance(millisOf(step.duration ?: style.hold))
            is DeleteStep -> delete(count = step.count ?: text.length)
        }
    }

    private fun type(phrase: String) {
        goal = TypingGoal(text)
        var index = 0
        while (index < phrase.length) {
            val length = glyphLength(text = phrase, index = index)
            text = text.plus(phrase.substring(startIndex = index, endIndex = index + length))
            advance(delayOf(previous = previous))
            previous = phrase[index + length - 1]
            keystrokes += 1
            note()
            index += length
        }
        goal.text = text
    }

    private fun advance(millis: Long) {
        elapsed += minOf(a = millis, b = Long.MAX_VALUE - elapsed)
    }

    private fun delete(count: Int) {
        var left = count
        while (left > 0 && !text.isEmpty) {
            text = text.withoutLast()
            previous = null
            advance(millisOf(style.deleteDelay))
            note()
            left -= 1
        }
    }

    private fun delayOf(previous: Char?): Long {
        val wobble = 1f + style.jitter * rangeOf(from = -1f, to = 1f, x = keystrokes, seed = seed)
        val typed = (style.typeDelay.inWholeMilliseconds * wobble).toLong()
        val isPunctuation = previous != null && previous in style.punctuation
        val pause = millisOf(style.punctuationDelay).takeIf { isPunctuation } ?: 0L
        return (typed + pause).coerceAtLeast(minimumValue = 0L)
    }

    private fun note() {
        written += TypewriterMark(at = elapsed, written = text, goal = goal)
    }
}

private fun millisOf(duration: Duration): Long = duration.inWholeMilliseconds.coerceAtLeast(minimumValue = 0L)
