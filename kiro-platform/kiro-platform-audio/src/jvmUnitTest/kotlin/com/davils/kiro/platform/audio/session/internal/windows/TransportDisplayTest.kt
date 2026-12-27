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

package com.davils.kiro.platform.audio.session.internal.windows

import com.davils.kiro.platform.audio.fixture.SystemSession
import com.davils.kiro.platform.audio.fixture.isCodecTest
import com.davils.kiro.platform.audio.output.internal.DesktopSystem
import com.davils.kiro.platform.audio.session.internal.SessionClock
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldNotBeNull
import kotlin.time.Duration.Companion.minutes

class TransportDisplayTest : FunSpec({
    val isHere = isCodecTest && DesktopSystem.current == DesktopSystem.Windows

    test("Windows takes what a player tells it").config(enabled = isHere) {
        val clock = SessionClock()
        val display = TransportDisplay.open(app = SystemSession.app, clock = clock, timeout = 1.minutes, onCommand = {})
        SystemSession.play(display = display.shouldNotBeNull(), clock = clock)
    }
})
