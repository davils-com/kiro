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

internal class VorbisMode(bits: PackedBits, mappings: Int) {
    val isLong: Boolean = bits.isSet()
    val mapping: Int

    init {
        val kinds = List(2) { bits.bits(KIND_BITS) }
        ensure(kinds.all { kind -> kind == 0 })
        mapping = bits.bits(MAPPING_BITS)
        ensure(mapping < mappings)
    }

    private companion object {
        const val KIND_BITS: Int = 16
        const val MAPPING_BITS: Int = 8
    }
}
