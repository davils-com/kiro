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

package com.davils.kiro.platform.audio.output.internal.windows

import com.davils.kiro.platform.audio.signal.internal.Speaker

internal object SpeakerPlaces {
    private val bits: Map<Speaker, Int> = mapOf(
        Speaker.Left to 0x1,
        Speaker.Right to 0x2,
        Speaker.Center to 0x4,
        Speaker.Low to 0x8,
        Speaker.BackLeft to 0x10,
        Speaker.BackRight to 0x20,
        Speaker.BackCenter to 0x100,
        Speaker.SideLeft to 0x200,
        Speaker.SideRight to 0x400,
    )

    fun of(channels: Int): Int = Speaker.of(channels).fold(0) { found, speaker -> found or bits.getValue(speaker) }
}
