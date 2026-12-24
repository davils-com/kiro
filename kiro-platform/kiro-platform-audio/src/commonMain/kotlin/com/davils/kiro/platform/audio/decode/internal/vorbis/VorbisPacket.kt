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

import com.davils.kiro.platform.audio.signal.internal.InverseCosine

internal class VorbisPacket(private val shape: VorbisShape, private val setup: VorbisSetup) {
    private val channels = shape.format.channels
    private val windows = Windows(shortSize = shape.shortSize, longSize = shape.longSize)
    private val transforms = mapOf(
        shape.shortSize to InverseCosine(shape.shortSize),
        shape.longSize to InverseCosine(shape.longSize),
    )
    private val modeBits = bitsFor(setup.modes.size - 1)
    private var tails: List<FloatArray>? = null

    fun reset() {
        tails = null
    }

    fun sizeOf(packet: ByteArray): Int? {
        val mode = modeOf(PackedBits(packet))
        return mode?.let(shape::sizeOf)
    }

    private fun modeOf(bits: PackedBits): VorbisMode? {
        val isSound = !bits.isSet() && !bits.isOver
        return setup.modes.getOrNull(bits.bits(modeBits)).takeIf { isSound }
    }

    fun decode(packet: ByteArray): FloatArray? {
        val bits = PackedBits(packet)
        val mode = modeOf(bits) ?: return null
        val size = shape.sizeOf(mode)
        val isLongLeft = mode.isLong && bits.isSet()
        val isLongRight = mode.isLong && bits.isSet()
        val spectra = spectraOf(bits = bits, mapping = setup.mappings[mode.mapping], size = size / 2)
        val transform = transforms.getValue(size)
        val blocks = spectra.map { lines ->
            val block = FloatArray(size)
            transform.transform(lines = lines, into = block)
            windows.apply(samples = block, isLongLeft = isLongLeft, isLongRight = isLongRight)
            block
        }
        val before = tails
        tails = blocks.map { block -> block.copyOfRange(fromIndex = size / 2, toIndex = size) }
        return before?.let { ends -> joined(tails = ends, blocks = blocks) }
    }

    private fun spectraOf(bits: PackedBits, mapping: Mapping, size: Int): List<FloatArray> {
        val curves = mapping.parts.map { part -> setup.floors[mapping.floorOf[part]].read(bits) }
        val quiet = curves.map { curve -> curve == null }.toMutableList()
        mapping.couplings.forEach { [first, second] ->
            val isBoth = quiet[first] && quiet[second]
            quiet[first] = isBoth
            quiet[second] = isBoth
        }
        val spectra = MutableList(channels) { FloatArray(0) }
        mapping.residueOf.forEachIndexed { part, residue ->
            val members = mapping.parts.indices.filter { channel -> mapping.parts[channel] == part }
            val silent = members.map { channel -> quiet[channel] }
            val lines = setup.residues[residue].read(bits = bits, size = size, silent = silent)
            members.forEachIndexed { index, channel -> spectra[channel] = lines[index] }
        }
        mapping.couplings.asReversed().forEach { [first, second] ->
            uncouple(sizes = spectra[first], angles = spectra[second])
        }
        curves.forEachIndexed { channel, curve ->
            if (curve == null) spectra[channel].fill(0f)
            curve?.apply(lines = spectra[channel], size = size)
        }
        return spectra
    }

    private fun uncouple(sizes: FloatArray, angles: FloatArray) {
        for (index in sizes.indices) {
            val size = sizes[index]
            val angle = angles[index]
            val isRaised = size > 0f == angle > 0f
            val other = (size - angle).takeIf { isRaised } ?: (size + angle)
            sizes[index] = size.takeIf { angle > 0f } ?: other
            angles[index] = other.takeIf { angle > 0f } ?: size
        }
    }

    private fun joined(tails: List<FloatArray>, blocks: List<FloatArray>): FloatArray {
        val tailSize = tails.first().size
        val half = blocks.first().size / 2
        val count = (tailSize + half) / 2
        val order = orders[channels] ?: tails.indices.toList()
        val samples = FloatArray(count * channels)
        order.forEachIndexed { place, channel ->
            val tail = tails[channel]
            val block = blocks[channel]
            for (index in 0..<count) {
                val fresh = index - count + half
                val old = tail.getOrNull(index) ?: 0f
                samples[index * channels + place] = old + (block[fresh.coerceAtLeast(0)].takeIf { fresh >= 0 } ?: 0f)
            }
        }
        return samples
    }

    private companion object {
        val orders: Map<Int, List<Int>> = mapOf(
            3 to listOf(0, 2, 1),
            5 to listOf(0, 2, 1, 3, 4),
            6 to listOf(0, 2, 1, 5, 3, 4),
            7 to listOf(0, 2, 1, 6, 5, 3, 4),
            8 to listOf(0, 2, 1, 7, 5, 6, 3, 4),
        )
    }
}
