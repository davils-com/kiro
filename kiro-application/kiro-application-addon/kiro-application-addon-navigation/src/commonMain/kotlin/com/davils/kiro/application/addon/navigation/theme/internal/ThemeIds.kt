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

package com.davils.kiro.application.addon.navigation.theme.internal

private const val MAX_LENGTH: Int = 48

private const val FALLBACK: String = "theme"

internal object ThemeIds {
    private val OTHER: Regex = Regex("[^a-z0-9]+")

    private val KEBAB: Regex = Regex("[a-z0-9]+(-[a-z0-9]+)*")

    fun isOwn(id: String): Boolean = KEBAB.matches(id)

    fun free(name: String, taken: Set<String>): String {
        val kebab = OTHER.replace(input = name.lowercase(), replacement = "-").take(MAX_LENGTH)
        val base = kebab.trim('-').ifEmpty { FALLBACK }
        val numbered = generateSequence(2) { number -> number + 1 }.map { number -> "$base-$number" }
        return (sequenceOf(base) + numbered).first { id -> id !in taken }
    }
}
