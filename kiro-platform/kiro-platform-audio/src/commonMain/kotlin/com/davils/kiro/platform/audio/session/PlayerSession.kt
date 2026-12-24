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

package com.davils.kiro.platform.audio.session

import com.davils.kiro.platform.audio.play.AudioPlayer
import com.davils.kiro.platform.audio.play.PlayerState
import com.davils.kiro.platform.audio.play.PlayerStatus
import kotlinx.coroutines.flow.combine
import kotlin.time.Duration

/**
 * Shows a player at the media controls and lets them steer it, until it is cancelled.
 *
 * @param app the application that plays.
 * @param player what is heard.
 * @param describe tells what to show of the current sound. By default the tags of its file, or its id without them.
 * @return `false` when there are no media controls here.
 * @since 1.0.0
 */
public suspend fun MediaControls.present(
    app: SessionApp,
    player: AudioPlayer,
    describe: (PlayerState) -> NowPlaying? = ::described,
): Boolean {
    val states = combine(player.state, player.settings) { state, settings ->
        val isAudible = state.status == PlayerStatus.Playing || state.status == PlayerStatus.Loading
        SessionState(
            now = describe(state),
            isPlaying = isAudible,
            position = state.position,
            speed = settings.speed,
            hasNext = true,
            hasPrevious = true,
        )
    }
    return present(app = app, states = states, onCommand = player::follow)
}

/**
 * Does what the media controls ask for.
 *
 * @param command what they ask for.
 * @since 1.0.0
 */
public fun AudioPlayer.follow(command: MediaCommand) {
    when (command) {
        MediaCommand.Play -> play()
        MediaCommand.Pause -> pause()
        MediaCommand.Toggle -> toggle()
        MediaCommand.Stop -> stop()
        MediaCommand.Next -> next()
        MediaCommand.Previous -> previous()
        is MediaCommand.Seek -> seek(command.position)
    }
}

private fun AudioPlayer.stop() {
    pause()
    seek(Duration.ZERO)
}

private fun AudioPlayer.toggle() {
    val status = state.value.status
    if (status == PlayerStatus.Playing || status == PlayerStatus.Loading) return pause()
    play()
}

private fun described(state: PlayerState): NowPlaying? {
    val item = state.item ?: return null
    return state.info?.let { info -> NowPlaying.of(info = info, fallback = item.id) } ?: NowPlaying(item.id)
}
