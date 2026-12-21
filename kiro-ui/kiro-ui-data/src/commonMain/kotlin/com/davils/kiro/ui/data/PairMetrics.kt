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

package com.davils.kiro.ui.data

import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.Dp

internal class PairMetrics(
    val leadWidth: Dp,
    val leadFraction: Float,
    val columnGap: Dp,
    val stackGap: Dp,
    val rowGap: Dp,
    val line: Dp,
    val alignment: Alignment.Vertical,
) {
    override fun equals(other: Any?): Boolean = other is PairMetrics && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    private fun values(): List<Any> = listOf(leadWidth, leadFraction, columnGap, stackGap, rowGap, line, alignment)
}
