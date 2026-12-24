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

package com.davils.kiro.platform.audio.pcm.internal

internal object Companding {
    private const val SIGN: Int = 0x80
    private const val EXPONENT_SHIFT: Int = 4
    private const val STEP_SHIFT: Int = 3
    private const val EXPONENT: Int = 0x07
    private const val MANTISSA: Int = 0x0F
    private const val EVEN_BITS: Int = 0x55
    private const val MU_BIAS: Int = 0x84
    private const val FULL: Float = 32_768f
    private const val HALF_STEP: Int = 8
    private const val LEADING: Int = 0x100
    private const val BYTE: Int = 0xFF

    fun muLaw(code: Int): Float {
        val value = code.inv() and BYTE
        val exponent = value shr EXPONENT_SHIFT and EXPONENT
        val step = value and MANTISSA shl STEP_SHIFT
        val size = (step + MU_BIAS shl exponent) - MU_BIAS
        val signed = (-size).takeIf { value and SIGN != 0 } ?: size
        return signed / FULL
    }

    fun aLaw(code: Int): Float {
        val value = code xor EVEN_BITS
        val exponent = value shr EXPONENT_SHIFT and EXPONENT
        val step = (value and MANTISSA shl EXPONENT_SHIFT) + HALF_STEP
        val size = step.takeIf { exponent == 0 } ?: (step + LEADING shl exponent - 1)
        return (size.takeIf { value and SIGN != 0 } ?: -size) / FULL
    }
}
