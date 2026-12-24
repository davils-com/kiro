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

import com.davils.kiro.platform.audio.fixture.SystemSession
import com.davils.kiro.platform.audio.fixture.isCodecTest
import com.davils.kiro.platform.audio.output.internal.DesktopSystem
import com.davils.kiro.platform.audio.session.internal.SessionClock
import com.davils.kiro.platform.foreign.macos.CoreFoundation
import com.davils.kiro.platform.foreign.macos.ObjectiveC
import com.davils.kore.core.annotation.DavilsInternal
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import java.lang.foreign.MemorySegment

private fun shown(name: String): MemorySegment {
    val center = ObjectiveC.ask(MediaPlayer.type("MPNowPlayingInfoCenter"), "defaultCenter")
    val key = CoreFoundation.constant(MediaPlayer.library, name)
    return ObjectiveC.ask(ObjectiveC.ask(center, "nowPlayingInfo"), "objectForKey:", key)
}

class NowPlayingDisplayTest : FunSpec({
    val isHere = isCodecTest && DesktopSystem.current == DesktopSystem.MacOs

    test("macOS knows what a player told it, and forgets it afterwards").config(enabled = isHere) {
        val clock = SessionClock()
        val display = NowPlayingDisplay.open(clock = clock, onCommand = {}).shouldNotBeNull()
        SystemSession.play(display = display, clock = clock) { state ->
            ObjectiveC.pooled {
                ObjectiveC.text(shown("MPMediaItemPropertyTitle")) shouldBe state.now?.title
                ObjectiveC.isNil(shown("MPMediaItemPropertyArtwork")) shouldBe (state.now?.cover == null)
                ObjectiveC.isNil(shown("MPMediaItemPropertyPlaybackDuration")) shouldBe (state.now?.length == null)
            }
        }
        ObjectiveC.pooled { ObjectiveC.text(shown("MPMediaItemPropertyTitle")) shouldBe null }
    }
})
