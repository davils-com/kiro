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

package com.davils.kiro.platform.audio.session.internal.windows

import com.davils.kiro.platform.audio.session.MediaCommand
import com.davils.kore.core.annotation.DavilsInternal
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContainExactly
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

private const val BUTTONS: Int = 10

class TransportCommandsTest : FunSpec({
    test("the buttons of Windows are commands, and the ones Kiro has no use for are nothing") {
        val heard = mutableListOf<MediaCommand>()
        val commands = TransportCommands(heard::add)
        for (button in -1..BUTTONS) commands.pressed(button)
        heard shouldContainExactly listOf(
            MediaCommand.Play,
            MediaCommand.Pause,
            MediaCommand.Stop,
            MediaCommand.Next,
            MediaCommand.Previous,
        )
    }

    test("a place before the start is the start") {
        val heard = mutableListOf<MediaCommand>()
        val commands = TransportCommands(heard::add)
        commands.placed(5.seconds)
        commands.placed((-1).seconds)
        heard shouldContainExactly listOf(MediaCommand.Seek(5.seconds), MediaCommand.Seek(Duration.ZERO))
    }
})
