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

package com.davils.kiro.platform.audio.session.internal

import com.davils.kiro.platform.audio.session.NowPlaying
import com.davils.kiro.platform.audio.session.SessionState
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds
import kotlin.time.TestTimeSource

private val Song: NowPlaying = NowPlaying(title = "Rain", length = 60.seconds)

class SessionClockTest : FunSpec({
    test("the first state is news") {
        val change = SessionClock(TestTimeSource()).take(SessionState())
        change.isContent shouldBe true
        change.isJump shouldBe false
        change.isDue shouldBe false
    }

    test("a sound that simply runs on is no news, until a while has gone by") {
        val time = TestTimeSource()
        val clock = SessionClock(time)
        val state = SessionState(now = Song, isPlaying = true)
        clock.take(state).isAny shouldBe true
        time += 2.seconds
        clock.take(state.copy(position = 2.seconds)).isAny shouldBe false
        time += 3.seconds
        val change = clock.take(state.copy(position = 5.seconds))
        change.isDue shouldBe true
        change.isJump shouldBe false
        change.isContent shouldBe false
    }

    test("a place that time does not explain is a jump") {
        val clock = SessionClock(TestTimeSource())
        val state = SessionState(now = Song)
        clock.take(state).isJump shouldBe false
        clock.take(state.copy(position = 900.milliseconds)).isJump shouldBe false
        clock.take(state.copy(position = 1_800.milliseconds)).isJump shouldBe true
        clock.take(state.copy(position = 1_900.milliseconds)).isAny shouldBe false
    }

    test("the place moves with the speed of the sound, and not beyond its end") {
        val time = TestTimeSource()
        val clock = SessionClock(time)
        clock.take(SessionState(now = Song, isPlaying = true, position = 10.seconds, speed = 2f)).isAny shouldBe true
        time += 5.seconds
        clock.position shouldBe 20.seconds
        time += 60.seconds
        clock.position shouldBe 60.seconds
    }

    test("the place of a held sound stays") {
        val time = TestTimeSource()
        val clock = SessionClock(time)
        clock.take(SessionState(now = Song, position = 10.seconds)).isAny shouldBe true
        time += 5.seconds
        clock.position shouldBe 10.seconds
    }
})
