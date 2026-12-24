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

package com.davils.kiro.ui.diagram.level.internal

internal class LevelEdge(
    val from: Int,
    val to: Int,
    val span: Int = 1,
    val label: LevelItem? = null,
    val tail: Float? = null,
    val head: Float? = null,
) {
    fun turned(): LevelEdge = LevelEdge(from = to, to = from, span = span, label = label, tail = head, head = tail)
}
