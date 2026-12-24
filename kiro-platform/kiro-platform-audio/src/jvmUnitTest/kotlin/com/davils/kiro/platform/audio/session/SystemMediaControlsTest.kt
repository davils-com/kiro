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

import com.davils.kiro.platform.audio.fixture.SystemSession
import com.davils.kiro.platform.audio.fixture.isCodecTest
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.flow.flow

class SystemMediaControlsTest : FunSpec({
    test("the operating system shows a player again and again").config(enabled = isCodecTest) {
        val states = flow { SystemSession.states.forEach { state -> emit(state) } }
        val controls = systemMediaControls()
        repeat(2) {
            controls.present(app = SystemSession.app, states = states, onCommand = {}) shouldBe true
        }
    }
})
