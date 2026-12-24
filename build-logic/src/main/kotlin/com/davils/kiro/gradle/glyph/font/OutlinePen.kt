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

package com.davils.kiro.gradle.glyph.font

private const val SAMPLES: Int = 16

internal class OutlinePen {
    private val parts = mutableListOf<String>()
    private val marks = mutableListOf<Step>()
    private var place = Step(x = 0, y = 0)
    private var isOpen: Boolean = false

    fun move(step: Step) {
        close()
        place += step
        parts += "M${place.x},${place.y}"
        isOpen = true
        marks += place
    }

    fun line(step: Step) {
        if (step.x == 0 && step.y == 0) return
        parts += "l${step.x},${step.y}"
        place += step
        marks += place
    }

    fun curve(first: Step, second: Step, third: Step) {
        val middle = first + second
        val end = middle + third
        parts += "c${first.x},${first.y},${middle.x},${middle.y},${end.x},${end.y}"
        (1..SAMPLES).forEach { sample ->
            val x = pointOf(first = first.x, second = middle.x, third = end.x, sample = sample)
            marks += place + Step(x = x, y = pointOf(first = first.y, second = middle.y, third = end.y, sample = sample))
        }
        place += end
    }

    fun outline(): Outline {
        close()
        return Outline(
            path = parts.joinToString(separator = " "),
            left = marks.minOfOrNull { mark -> mark.x } ?: 0,
            right = marks.maxOfOrNull { mark -> mark.x } ?: 0,
            top = marks.maxOfOrNull { mark -> mark.y } ?: 0,
            bottom = marks.minOfOrNull { mark -> mark.y } ?: 0,
        )
    }

    private fun close() {
        if (isOpen) parts += "Z"
        isOpen = false
    }

    private fun pointOf(first: Int, second: Int, third: Int, sample: Int): Int {
        val rest = SAMPLES - sample
        val early = first * rest * rest * sample * TRIPLE
        val late = second * rest * sample * sample * TRIPLE
        return Math.floorDiv(early + late + third * sample * sample * sample, SAMPLES * SAMPLES * SAMPLES)
    }

    private companion object {
        private const val TRIPLE: Int = 3
    }
}
