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

import com.davils.kiro.platform.foreign.SystemLocale
import com.davils.kiro.platform.foreign.isWindowsSystemTest
import com.davils.kore.core.annotation.DavilsInternal
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain

class SystemReadingsTest : FunSpec({
    test("the fake hands out the zone and the locale it is given") {
        val system = FakeWindowsSystem()
        system.timeZone() shouldBe "Europe/Berlin"
        system.locale() shouldBe SystemLocale(listOf("en-US"), "US")
        system.zone = "Asia/Tokyo"
        system.timeZone() shouldBe "Asia/Tokyo"
        system.isRefusing = true
        system.timeZone() shouldBe null
        system.locale() shouldBe null
    }

    test("Windows names its zone as IANA does and its languages").config(enabled = isWindowsSystemTest) {
        val system = Win32System(isNativeAllowed = true)
        system.timeZone().shouldNotBeNull() shouldContain "/"
        system.locale().shouldNotBeNull()
        Win32System(isNativeAllowed = false).timeZone() shouldBe null
        Win32System(isNativeAllowed = false).locale() shouldBe null
    }
})
