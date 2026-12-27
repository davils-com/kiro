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

package com.davils.kiro.ui.components.chart.cartesian

internal data class ChartSpan(val start: Double, val end: Double, val isKnown: Boolean = true)

internal fun ChartSpan.at(progress: Float): Double = start + (end - start) * progress

internal fun List<ChartSpan>.runs(): List<List<IndexedValue<ChartSpan>>> {
    val runs = mutableListOf(mutableListOf<IndexedValue<ChartSpan>>())
    withIndex().forEach { found ->
        if (found.value.isKnown) runs.last() += found
        if (!found.value.isKnown) runs += mutableListOf<IndexedValue<ChartSpan>>()
    }
    return runs.filter { run -> run.isNotEmpty() }
}
