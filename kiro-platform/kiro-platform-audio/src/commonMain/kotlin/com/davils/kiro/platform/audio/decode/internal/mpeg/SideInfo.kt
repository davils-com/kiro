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

internal class SideInfo(reader: BitReader, head: MpegHead) {
    val reservoir: Int = reader.bits(RESERVOIR_BITS.takeIf { head.isFull } ?: HALF_RESERVOIR_BITS)

    val shared: List<BooleanArray>

    val granules: List<List<Granule>>

    init {
        val fullPadding = STEREO_PADDING.takeIf { head.channels == 2 } ?: MONO_PADDING
        reader.skip(fullPadding.takeIf { head.isFull } ?: head.channels)
        shared = List(head.channels) { BooleanArray(SHARED) { head.isFull && reader.bit() == 1 } }
        granules = List(head.granules) { List(head.channels) { Granule(reader = reader, head = head) } }
    }

    private companion object {
        const val RESERVOIR_BITS: Int = 9
        const val HALF_RESERVOIR_BITS: Int = 8
        const val MONO_PADDING: Int = 5
        const val STEREO_PADDING: Int = 3
        const val SHARED: Int = 4
    }
}
