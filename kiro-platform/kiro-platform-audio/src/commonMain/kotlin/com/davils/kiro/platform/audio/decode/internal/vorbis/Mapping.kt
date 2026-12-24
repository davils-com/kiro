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

package com.davils.kiro.platform.audio.decode.internal.vorbis

internal class Mapping(bits: PackedBits, channels: Int, floors: Int, residues: Int) {
    val couplings: List<Pair<Int, Int>>
    val parts: List<Int>
    val floorOf: List<Int>
    val residueOf: List<Int>

    init {
        ensure(bits.bits(KIND_BITS) == 0)
        val count = bits.bits(PART_BITS.takeIf { bits.isSet() } ?: 0) + 1
        val hasPairs = bits.isSet()
        val pairs = bits.takeIf { hasPairs }?.let { source -> source.bits(BYTE) + 1 } ?: 0
        val channelBits = bitsFor(channels - 1)
        couplings = List(pairs) { bits.bits(channelBits) to bits.bits(channelBits) }
        ensure(couplings.all { [size, angle] -> size != angle && maxOf(a = size, b = angle) < channels })
        ensure(bits.bits(2) == 0)
        parts = List(channels) { bits.bits(PART_BITS.takeIf { count > 1 } ?: 0) }
        ensure(parts.all { part -> part < count })
        val choices = List(count) { List(CHOICES) { bits.bits(BYTE) } }
        floorOf = choices.map { choice -> choice[1] }
        residueOf = choices.map { choice -> choice[2] }
        ensure(floorOf.all { floor -> floor < floors } && residueOf.all { residue -> residue < residues })
    }

    private companion object {
        const val KIND_BITS: Int = 16
        const val PART_BITS: Int = 4
        const val BYTE: Int = 8
        const val CHOICES: Int = 3
    }
}
