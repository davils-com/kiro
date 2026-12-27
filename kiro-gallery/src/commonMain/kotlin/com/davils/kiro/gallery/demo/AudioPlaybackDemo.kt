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

package com.davils.kiro.gallery.demo

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.gallery.demo.signal.DemoSource
import com.davils.kiro.gallery.demo.signal.demoDecoders
import com.davils.kiro.platform.audio.session.SessionApp
import com.davils.kiro.ui.audio.ambient.SpectrumBars
import com.davils.kiro.ui.audio.card.AudioPlayerCard
import com.davils.kiro.ui.audio.meter.LevelMeter
import com.davils.kiro.ui.audio.playback.AudioSessionEffect
import com.davils.kiro.ui.audio.playback.rememberAudioPlayback
import com.davils.kiro.ui.audio.playback.rememberAudioSpectrum
import com.davils.kiro.ui.audio.playback.rememberHeldAudioLevels
import com.davils.kiro.ui.audio.rememberAudioPlayerState

private val App: SessionApp = SessionApp(id = "kiro_gallery", name = "Kiro Gallery")

@Composable
internal fun AudioPlaybackDemo() {
    val state = rememberAudioPlayerState(queue = remember { sampleTracks() })
    val playback = rememberAudioPlayback(state = state, decoders = demoDecoders) { track -> DemoSource(track.duration) }
    if (state.isPlaying || state.position.isPositive()) AudioSessionEffect(playback = playback, app = App)
    val levels = rememberHeldAudioLevels(playback)
    val spectrum by rememberAudioSpectrum(playback = playback, bands = 48)
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(32.dp),
        verticalArrangement = Arrangement.spacedBy(32.dp),
    ) {
        AudioPlayerCard(state = state, onAction = playback::onAction)
        Column(verticalArrangement = Arrangement.spacedBy(24.dp)) {
            SpectrumBars(spectrum = spectrum, modifier = Modifier.width(360.dp))
            LevelMeter(levels = levels.value, onResetClip = levels::resetClip)
        }
    }
}
