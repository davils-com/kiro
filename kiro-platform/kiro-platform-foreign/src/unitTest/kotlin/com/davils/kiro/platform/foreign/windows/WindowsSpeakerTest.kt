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

package com.davils.kiro.platform.foreign.windows

import com.davils.kiro.platform.foreign.isWindowsSystemTest
import com.davils.kore.core.annotation.DavilsInternal
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

private const val RATE: Int = 48_000

private const val BOTH: Int = 3

private fun opened(): Result<WindowsSpeaker> =
    runCatching { WindowsSpeaker(endpoint = null, rate = RATE, channels = 2, places = BOTH) }

private fun play(speaker: WindowsSpeaker) {
    val frames = speaker.size / 2
    speaker.put(samples = FloatArray(speaker.size * 2), start = 0, count = frames * 2)
    speaker.waiting shouldBe frames
    speaker.start()
    speaker.stop()
    speaker.reset()
    speaker.waiting shouldBe 0
    speaker.close()
    speaker.close()
    shouldThrow<IllegalStateException> { speaker.waiting }
}

class WindowsSpeakerTest : FunSpec({
    test("the usual device plays silence, and a machine without sound says so").config(enabled = isWindowsSystemTest) {
        val listed = runCatching(WindowsSpeaker::endpoints)
        val usual = runCatching(WindowsSpeaker::usualEndpoint)
        val speaker = opened()
        val refusals = listOfNotNull(listed.exceptionOrNull(), usual.exceptionOrNull(), speaker.exceptionOrNull())
        refusals.forEach { refusal -> refusal.shouldBeInstanceOf<IllegalStateException>() }
        val name = usual.getOrNull()
        speaker.isSuccess shouldBe (name != null)
        (name == null || name in listed.getOrThrow()) shouldBe true
        speaker.onSuccess(::play)
    }

    test("a device nobody knows is refused").config(enabled = isWindowsSystemTest) {
        shouldThrow<IllegalStateException> {
            WindowsSpeaker(endpoint = "kiro", rate = RATE, channels = 2, places = BOTH)
        }
    }
})
