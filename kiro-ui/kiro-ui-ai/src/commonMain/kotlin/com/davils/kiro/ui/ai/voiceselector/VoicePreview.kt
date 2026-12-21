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

package com.davils.kiro.ui.ai.voiceselector

import androidx.compose.runtime.Immutable

/**
 * Lets the rows of a [VoiceSelector] play a sample of their voice; the caller plays it, Kiro only shows the buttons.
 *
 * @property onPreview called with the [VoiceOption.id] of a voice to play its sample, or with `null` to stop the
 * sample that plays.
 * @property playing the [VoiceOption.id] of the voice whose sample plays, or `null` while none plays.
 * @since 1.0.0
 */
@Immutable
public class VoicePreview(public val onPreview: (id: String?) -> Unit, public val playing: String? = null) {
    /**
     * Returns a copy of this preview with the given values changed.
     *
     * @since 1.0.0
     */
    public fun copy(onPreview: (id: String?) -> Unit = this.onPreview, playing: String? = this.playing): VoicePreview =
        VoicePreview(onPreview = onPreview, playing = playing)

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is VoicePreview) return false
        return onPreview == other.onPreview && playing == other.playing
    }

    override fun hashCode(): Int = HASH * onPreview.hashCode() + playing.hashCode()

    override fun toString(): String = "VoicePreview(onPreview=$onPreview, playing=${playing ?: "null"})"
}

private const val HASH: Int = 31
