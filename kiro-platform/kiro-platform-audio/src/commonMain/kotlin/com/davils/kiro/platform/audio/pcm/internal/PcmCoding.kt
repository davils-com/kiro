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

import com.davils.kiro.platform.audio.decode.internal.big
import com.davils.kiro.platform.audio.decode.internal.little

private const val BYTE_BITS: Int = 8
private const val MIDDLE: Int = 128

internal enum class PcmCoding(val size: Int) {
    Unsigned8(Byte.SIZE_BYTES),
    Signed8(Byte.SIZE_BYTES),
    Signed16(Short.SIZE_BYTES),
    Signed24(Short.SIZE_BYTES + Byte.SIZE_BYTES),
    Signed32(Int.SIZE_BYTES),
    Float32(Float.SIZE_BYTES),
    Float64(Double.SIZE_BYTES),
    ALaw(Byte.SIZE_BYTES),
    MuLaw(Byte.SIZE_BYTES),
    ;

    val bits: Int get() = size * BYTE_BITS

    fun decode(bytes: ByteArray, isBig: Boolean = false): FloatArray = FloatArray(bytes.size / size) { index ->
        val at = index * size
        sampleOf(bytes.big(index = at, size = size).takeIf { isBig } ?: bytes.little(index = at, size = size))
    }

    private fun sampleOf(value: Long): Float = when (this) {
        Unsigned8 -> (value - MIDDLE).toFloat() / MIDDLE
        Signed8, Signed16, Signed24, Signed32 -> scaled(value)
        Float32 -> finite(Float.fromBits(value.toInt()))
        Float64 -> finite(Double.fromBits(value).toFloat())
        ALaw -> Companding.aLaw(value.toInt())
        MuLaw -> Companding.muLaw(value.toInt())
    }

    private fun scaled(value: Long): Float {
        val unused = Long.SIZE_BITS - bits
        val signed = value shl unused shr unused
        return (signed.toDouble() / (1L shl bits - 1)).toFloat()
    }

    private fun finite(value: Float): Float = value.takeIf { sample -> sample.isFinite() } ?: 0f
}
