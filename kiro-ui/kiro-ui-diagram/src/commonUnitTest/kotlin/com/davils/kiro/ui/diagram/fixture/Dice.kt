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

package com.davils.kiro.ui.diagram.fixture

private const val FACTOR: Long = 48_271L
private const val PRIME: Long = 2_147_483_647L

internal class Dice(seed: Int) {
    private var state: Long = seed + 1L

    fun next(until: Int): Int {
        state = state * FACTOR % PRIME
        return (state % until).toInt()
    }
}
