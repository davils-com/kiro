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

package com.davils.kiro.ui.markdown.internal

import kotlin.uuid.Uuid

private const val PRIME: Long = 2_147_483_647

private val seed: Int = Uuid.random().hashCode()
private val factor: Long = seed.mod(PRIME - 1) + 1

internal class Name(val text: String) {
    override fun equals(other: Any?): Boolean = other is Name && text == other.text

    override fun hashCode(): Int = hashOf(text = text, factor = factor)

    override fun toString(): String = text
}

internal fun hashOf(text: String, factor: Long): Int =
    text.fold(1L) { sum, character -> (sum + character.code) * factor % PRIME }.toInt()
