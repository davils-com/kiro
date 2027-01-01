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

internal data class SignBox(val width: Int, val height: Int, val line: Int) {
    val middleX: Int get() = width / 2

    val middleY: Int get() = height / 2
}

internal fun SignBox.thicknessOf(weight: Int): Int = (line * 2).takeIf { weight == HEAVY } ?: line
