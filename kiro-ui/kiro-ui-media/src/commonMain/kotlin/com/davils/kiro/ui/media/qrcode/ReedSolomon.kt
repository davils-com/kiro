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

private const val HIGH_BIT: Int = 7
private const val FIELD: Int = 0x11D
private const val GENERATOR: Int = 0x02

internal class ReedSolomon(degree: Int) {
    private val divisor: IntArray = divisorOf(degree)

    fun remainder(data: List<Int>): List<Int> {
        val result = IntArray(divisor.size)
        data.forEach { byte ->
            val factor = byte xor result[0]
            result.copyInto(destination = result, destinationOffset = 0, startIndex = 1)
            result[result.lastIndex] = 0
            divisor.forEachIndexed { index, coefficient ->
                result[index] = result[index] xor multiply(x = coefficient, y = factor)
            }
        }
        return result.toList()
    }

    companion object {
        fun multiply(x: Int, y: Int): Int {
            var product = 0
            for (bit in HIGH_BIT downTo 0) {
                product = product shl 1 xor (product ushr HIGH_BIT) * FIELD
                product = product xor (y ushr bit and 1) * x
            }
            return product
        }

        private fun divisorOf(degree: Int): IntArray {
            val result = IntArray(degree)
            result[degree - 1] = 1
            var root = 1
            repeat(degree) {
                for (index in 0 until degree) {
                    result[index] = multiply(x = result[index], y = root)
                    if (index + 1 < degree) result[index] = result[index] xor result[index + 1]
                }
                root = multiply(x = root, y = GENERATOR)
            }
            return result
        }
    }
}
