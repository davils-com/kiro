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

import com.davils.kiro.platform.audio.decode.internal.latin
import com.davils.kiro.platform.audio.decode.internal.unsigned

internal class VorbisSetup(packet: ByteArray, channels: Int, chain: Allowance? = null) {
    val floors: List<Floor>
    val residues: List<Residue>
    val mappings: List<Mapping>
    val modes: List<VorbisMode>

    init {
        ensure(isHead(packet = packet, kind = SETUP))
        val bits = PackedBits(bytes = packet, start = HEAD)
        val allowance = Allowance(whole = chain)
        val books = List(bits.bits(BYTE) + 1) { Codebook(bits = bits, allowance = allowance) }
        val times = List(bits.bits(COUNT_BITS) + 1) { bits.bits(SHORT) }
        ensure(times.all { time -> time == 0 })
        floors = List(bits.bits(COUNT_BITS) + 1) { floorOf(bits = bits, books = books) }
        residues = List(bits.bits(COUNT_BITS) + 1) { Residue(bits = bits, books = books) }
        mappings = List(bits.bits(COUNT_BITS) + 1) {
            Mapping(bits = bits, channels = channels, floors = floors.size, residues = residues.size)
        }
        modes = List(bits.bits(COUNT_BITS) + 1) { VorbisMode(bits = bits, mappings = mappings.size) }
        ensure(bits.isSet())
        bits.check()
    }

    private fun floorOf(bits: PackedBits, books: List<Codebook>): Floor {
        val kind = bits.bits(SHORT)
        ensure(kind <= 1)
        bits.check()
        if (kind == 0) return SpectralFloor(bits = bits, books = books)
        return LineFloor(bits = bits, books = books)
    }

    companion object {
        const val HEAD: Int = 7
        const val IDENTITY: Int = 1
        const val TEXTS: Int = 3
        private const val SETUP: Int = 5
        private const val BYTE: Int = 8
        private const val SHORT: Int = 16
        private const val COUNT_BITS: Int = 6
        private const val NAME: String = "vorbis"

        fun isHead(packet: ByteArray, kind: Int): Boolean =
            packet.size >= HEAD && packet.unsigned(0) == kind && packet.latin(index = 1, size = NAME.length) == NAME
    }
}
