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

package com.davils.kiro.platform.audio.decode.internal.mpeg

import com.davils.kiro.platform.audio.decode.internal.BitReader

internal class MpegFrame(private val channels: Int) {
    private val parts = List(channels) { MpegChannel() }
    private var saved = ByteArray(0)

    fun decode(bytes: ByteArray, head: MpegHead): FloatArray {
        val side = SideInfo(
            reader = BitReader(bytes = bytes, start = head.sideStart, end = head.sideStart + head.sideSize),
            head = head,
        )
        val own = bytes.copyOfRange(fromIndex = head.sideStart + head.sideSize, toIndex = bytes.size)
        val isWhole = side.reservoir <= saved.size
        val main = saved.copyOfRange(fromIndex = (saved.size - side.reservoir).coerceAtLeast(0), toIndex = saved.size)
        val data = main + own + ByteArray(SPARE)
        val reader = BitReader(bytes = data, start = 0, end = data.size)
        val samples = FloatArray(head.frames * channels)
        side.granules.forEachIndexed { index, granules ->
            spectra(reader = reader, side = side, index = index, head = head, isWhole = isWhole)
            val offset = index * MpegHead.GRANULE * channels
            granules.forEachIndexed { channel, granule ->
                val slots = Slot.of(granule = granule, rateIndex = head.rateIndex)
                parts[channel].play(
                    granule = granule,
                    slots = slots,
                    into = samples,
                    offset = offset + channel,
                    step = channels,
                )
            }
        }
        val kept = saved + own
        saved = kept.copyOfRange(fromIndex = (kept.size - RESERVOIR).coerceAtLeast(0), toIndex = kept.size)
        return samples
    }

    private fun spectra(reader: BitReader, side: SideInfo, index: Int, head: MpegHead, isWhole: Boolean) {
        val granules = side.granules[index]
        granules.forEachIndexed { channel, granule ->
            val end = reader.position + granule.size
            val isInside = isWhole && end <= reader.position + reader.bitsLeft
            val isRead = isInside &&
                spectrum(reader = reader, side = side, index = index, channel = channel, head = head)
            if (!isRead) parts[channel].spectrum.fill(0f)
            reader.moveTo(minOf(a = end, b = reader.position + reader.bitsLeft))
        }
        if (channels == 2) {
            val [left, right] = parts
            JointStereo(left = left.spectrum, right = right.spectrum, head = head).apply(
                slots = Slot.of(granule = granules[1], rateIndex = head.rateIndex),
                factors = right.factors[index],
                scaleCode = granules[1].scaleCode,
            )
        }
    }

    private fun spectrum(reader: BitReader, side: SideInfo, index: Int, channel: Int, head: MpegHead): Boolean {
        val granule = side.granules[index][channel]
        val end = reader.position + granule.size
        val part = parts[channel]
        val factors = part.factors[index]
        val isIntensity = head.isIntensity && channel == 1
        val earlier = part.factors[0].takeIf { index > 0 }
        if (head.isFull) {
            factors.readFull(reader = reader, granule = granule, shared = side.shared[channel], earlier = earlier)
        }
        if (!head.isFull) factors.readHalf(reader = reader, granule = granule, isIntensity = isIntensity)
        val isRead = SpectrumReader(reader = reader, granule = granule, lines = part.lines).read(end)
        val slots = Slot.of(granule = granule, rateIndex = head.rateIndex)
        if (isRead) {
            Dequantizer.apply(
                lines = part.lines,
                granule = granule,
                slots = slots,
                factors = factors,
                into = part.spectrum,
            )
        }
        return isRead
    }

    private companion object {
        const val SPARE: Int = 2_048
        const val RESERVOIR: Int = 511
    }
}
