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

package com.davils.kiro.ui.effects.cursor

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.PointerEventType
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class PointerTrackTest : FunSpec({
    test("the track follows the pointer from its entry to its exit and keeps the last place") {
        val track = PointerTrack()
        track.isInside shouldBe false
        track.follow(type = PointerEventType.Enter, position = Offset(x = 10f, y = 20f))
        track.follow(type = PointerEventType.Move, position = Offset(x = 30f, y = 40f))
        "${track.x} ${track.y} ${track.isInside}" shouldBe "30.0 40.0 true"
        track.follow(type = PointerEventType.Exit, position = Offset.Zero)
        "${track.x} ${track.y} ${track.isInside}" shouldBe "30.0 40.0 false"
    }
})
