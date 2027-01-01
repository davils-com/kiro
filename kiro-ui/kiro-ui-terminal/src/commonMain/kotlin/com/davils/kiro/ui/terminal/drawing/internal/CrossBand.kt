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

package com.davils.kiro.ui.terminal.drawing.internal

internal class CrossBand(private val middle: Int, private val box: SignBox) {
    private val half: Int = box.line / 2

    fun startOf(weight: Int): Int = middle - gapOf(weight) - halfOf(weight)

    fun endOf(weight: Int): Int {
        val last = middle + gapOf(weight) - halfOf(weight)
        return last + box.thicknessOf(weight)
    }

    fun innerStart(): Int = middle + box.line - half

    fun innerEnd(): Int = middle - half

    fun at(offset: Int, weight: Int): Int = middle + offset * box.line - halfOf(weight)

    private fun gapOf(weight: Int): Int = box.line.takeIf { weight == DOUBLE } ?: 0

    private fun halfOf(weight: Int): Int = box.thicknessOf(weight) / 2
}
