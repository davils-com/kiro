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

package com.davils.kiro.platform.foreign.linux

import com.davils.katalog.files.Disk
import com.davils.kiro.platform.foreign.isLinuxSystemTest
import com.davils.kore.core.annotation.DavilsInternal
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers

private suspend fun outside(dispatcher: CoroutineDispatcher = Dispatchers.IO): FlatpakSandbox? =
    Flatpak.detect({ null }, Disk(dispatcher))

class LinuxSystemTest : FunSpec({
    test("a watch of the clock starts and ends").config(enabled = isLinuxSystemTest) {
        val watched = TimerFdSystem(isNativeAllowed = true).followClock {}
        watched shouldNotBe null
        watched?.use { watch ->
            watch.close()
            "$watch" shouldBe "ClockWatch(isClosed=true)"
        }
    }

    test("a process outside of Flatpak is found outside").config(enabled = isLinuxSystemTest) {
        outside() shouldBe null
    }
})
