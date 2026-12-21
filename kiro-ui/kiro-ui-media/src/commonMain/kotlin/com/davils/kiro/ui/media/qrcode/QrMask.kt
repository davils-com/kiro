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

package com.davils.kiro.ui.media.qrcode

private const val THREE: Int = 3

internal enum class QrMask(private val rule: (x: Int, y: Int) -> Boolean) {
    Checker({ x, y -> (x + y) % 2 == 0 }),
    Rows({ _, y -> y % 2 == 0 }),
    Columns({ x, _ -> x % THREE == 0 }),
    Diagonals({ x, y -> (x + y) % THREE == 0 }),
    Blocks({ x, y -> (x / THREE + y / 2) % 2 == 0 }),
    Products({ x, y -> x * y % 2 + x * y % THREE == 0 }),
    ProductParity({ x, y -> (x * y % 2 + x * y % THREE) % 2 == 0 }),
    SumParity({ x, y -> ((x + y) % 2 + x * y % THREE) % 2 == 0 }),
    ;

    fun inverts(x: Int, y: Int): Boolean = rule(x, y)
}
