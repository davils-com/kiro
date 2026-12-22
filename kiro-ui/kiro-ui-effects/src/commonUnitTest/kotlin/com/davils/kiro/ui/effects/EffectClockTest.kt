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

package com.davils.kiro.ui.effects

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.unit.IntSize
import com.davils.kiro.ui.core.motion.isShown
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val FIRST: Long = 1_000L
private const val STEP: Long = 16_000_000L
private const val STALL: Long = 5_000_000_000L
private const val LONGEST: Long = 100_000_000L
private const val SIDE: Int = 100

class EffectClockTest : FunSpec({
    test("a clock counts the time between its frames and not the time before the first") {
        val clock = EffectClock()
        clock.frame(now = FIRST)
        clock.nanos shouldBe 0L
        clock.frame(now = FIRST + STEP)
        clock.nanos shouldBe STEP
    }

    test("a clock that rested does not count the rest") {
        val clock = EffectClock()
        clock.frame(now = FIRST)
        clock.frame(now = FIRST + STEP)
        clock.rest()
        clock.frame(now = FIRST + STALL)
        clock.nanos shouldBe STEP
    }

    test("a clock holds a stalled frame to a tenth of a second and never runs backwards") {
        val clock = EffectClock()
        clock.advance(deltaNanos = STALL)
        clock.nanos shouldBe LONGEST
        clock.advance(deltaNanos = -STEP)
        clock.nanos shouldBe LONGEST
        clock.restart()
        clock.nanos shouldBe 0L
    }

    test("a playback plays, pauses and toggles") {
        val playback = EffectPlayback()
        playback.isPlaying shouldBe true
        playback.pause()
        playback.isPlaying shouldBe false
        playback.toggle()
        playback.isPlaying shouldBe true
        playback.toggle()
        playback.play()
        playback.isPlaying shouldBe true
    }

    test("an effect runs only while it plays, is visible, may move and nobody is on it") {
        val activity = EffectActivity()
        activity.isRunning(isPlaying = true, isReduced = false, isRestedWhenEngaged = true) shouldBe true
        activity.isRunning(isPlaying = false, isReduced = false, isRestedWhenEngaged = true) shouldBe false
        activity.isRunning(isPlaying = true, isReduced = true, isRestedWhenEngaged = true) shouldBe false
        activity.isHovered = true
        activity.isRunning(isPlaying = true, isReduced = false, isRestedWhenEngaged = true) shouldBe false
        activity.isRunning(isPlaying = true, isReduced = false, isRestedWhenEngaged = false) shouldBe true
        activity.isHovered = false
        activity.isFocused = true
        activity.isEngaged shouldBe true
        activity.isFocused = false
        activity.isVisible = false
        activity.isRunning(isPlaying = true, isReduced = false, isRestedWhenEngaged = false) shouldBe false
    }

    test("the pointer is over an effect from its entry to its exit") {
        isOver(type = PointerEventType.Enter, wasOver = false) shouldBe true
        isOver(type = PointerEventType.Move, wasOver = true) shouldBe true
        isOver(type = PointerEventType.Move, wasOver = false) shouldBe false
        isOver(type = PointerEventType.Exit, wasOver = true) shouldBe false
    }

    test("an effect is shown while a part of it lies in the window") {
        val window = IntSize(width = SIDE, height = SIDE)
        val inside = Rect(left = 0f, top = 0f, right = 10f, bottom = 10f)
        val outside = Rect(left = 0f, top = 200f, right = 10f, bottom = 210f)
        isShown(bounds = inside, window = window) shouldBe true
        isShown(bounds = outside, window = window) shouldBe false
        isShown(bounds = Rect.Zero, window = window) shouldBe false
        isShown(bounds = outside, window = IntSize.Zero) shouldBe true
    }
})
