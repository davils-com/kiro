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

@file:OptIn(DavilsInternal::class)

package com.davils.kiro.platform.audio.session.internal.macos

import com.davils.kiro.platform.audio.session.MediaCommand
import com.davils.kiro.platform.audio.session.SessionState
import com.davils.kiro.platform.foreign.Foreign
import com.davils.kiro.platform.foreign.builtOn
import com.davils.kiro.platform.foreign.macos.ObjectiveC
import com.davils.kiro.platform.foreign.releaseAll
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.annotation.DavilsPlatformBinding
import java.lang.foreign.MemorySegment
import java.lang.foreign.ValueLayout
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

@DavilsPlatformBinding
internal object RemoteCommands {
    private const val DONE: Long = 0
    private const val FAILED: Long = 200
    private const val PLACE: String = "changePlaybackPositionCommand"

    private val commands: Map<String, (MemorySegment) -> MediaCommand> = mapOf(
        "playCommand" to { MediaCommand.Play },
        "pauseCommand" to { MediaCommand.Pause },
        "togglePlayPauseCommand" to { MediaCommand.Toggle },
        "stopCommand" to { MediaCommand.Stop },
        "nextTrackCommand" to { MediaCommand.Next },
        "previousTrackCommand" to { MediaCommand.Previous },
        PLACE to { event -> MediaCommand.Seek(placeOf(event)) },
    )

    private val blocks: Map<String, MemorySegment> by lazy {
        commands.mapValues { [_, command] -> ObjectiveC.block(handlerOf(command)) }
    }

    private val targets: MutableMap<String, MemorySegment> = mutableMapOf()

    @Volatile
    private var listener: ((MediaCommand) -> Unit)? = null

    @Synchronized
    fun enter(onCommand: (MediaCommand) -> Unit) {
        listener = onCommand
        if (targets.isNotEmpty()) return
        builtOn(::drop) {
            blocks.forEach { [name, block] ->
                val target = ObjectiveC.ask(commandOf(name), "addTargetWithHandler:", block)
                targets[name] = ObjectiveC.ask(target, "retain")
            }
        }
    }

    @Synchronized
    fun leave(onCommand: (MediaCommand) -> Unit): Boolean {
        if (listener !== onCommand) return false
        ObjectiveC.pooled(::drop)
        return true
    }

    private fun drop() {
        listener = null
        val added = targets.toMap()
        targets.clear()
        added.forEach { [name, target] ->
            releaseAll(
                { ObjectiveC.tell(commandOf(name), "removeTarget:", target) },
                { ObjectiveC.release(target) },
            )
        }
    }

    fun allow(state: SessionState) {
        val isLoaded = state.now != null
        blocks.keys.forEach { name -> enable(name, isLoaded) }
        enable(name = "nextTrackCommand", isEnabled = isLoaded && state.hasNext)
        enable(name = "previousTrackCommand", isEnabled = isLoaded && state.hasPrevious)
        enable(name = PLACE, isEnabled = state.now?.length != null)
    }

    private fun enable(name: String, isEnabled: Boolean) {
        ObjectiveC.tell(commandOf(name), "setEnabled:", 1.takeIf { isEnabled } ?: 0)
    }

    private fun commandOf(name: String): MemorySegment {
        val center = ObjectiveC.ask(MediaPlayer.type("MPRemoteCommandCenter"), "sharedCommandCenter")
        return ObjectiveC.ask(center, name)
    }

    private fun handlerOf(command: (MemorySegment) -> MediaCommand): MemorySegment {
        val parameters = listOf(ValueLayout.ADDRESS, ValueLayout.ADDRESS)
        return Foreign.callback(parameters, ValueLayout.JAVA_LONG, FAILED) { arguments ->
            val event = arguments[1] as? MemorySegment ?: MemorySegment.NULL
            val done = listener?.invoke(command(event))
            DONE.takeIf { done != null } ?: FAILED
        }
    }

    private fun placeOf(event: MemorySegment): Duration {
        val place = ObjectiveC.decimal(event, "positionTime").seconds
        return place.coerceAtLeast(Duration.ZERO)
    }
}
