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

package com.davils.kiro.platform.terminal.picture.kitty.internal

internal class Placeholder(
    val column: Int,
    val front: Int,
    val underline: Int,
    val row: Int,
    val place: Int,
    val high: Int,
) {
    fun follows(other: Placeholder): Boolean {
        val isSame = front == other.front && underline == other.underline && high == other.high
        return isSame && row == other.row && place == other.place + 1 && column == other.column + 1
    }
}
