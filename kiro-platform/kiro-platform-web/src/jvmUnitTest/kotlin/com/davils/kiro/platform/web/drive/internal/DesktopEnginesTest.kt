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

package com.davils.kiro.platform.web.drive.internal

import com.davils.kiro.platform.web.page.WebFailure
import com.davils.kiro.platform.web.page.WebFailureReason
import com.davils.kore.core.outcome.failureOrNull
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val MAC: String = "Mac OS X"

class DesktopEnginesTest : FunSpec({
    test("a system without an engine says so") {
        val engine = DesktopEngines.current(system = "Plan 9", isNativeAllowed = true, isHeadless = false)

        engine.capabilities.isAvailable shouldBe false
        engine.open().failureOrNull() shouldBe WebFailure(WebFailureReason.EngineMissing)
    }

    test("an application without native access hears that") {
        val engine = DesktopEngines.current(system = MAC, isNativeAllowed = false, isHeadless = false)

        engine.open().failureOrNull() shouldBe WebFailure(WebFailureReason.NativeAccessDenied)
    }

    test("a Mac has WebKit, unless nobody can see it") {
        val shown = DesktopEngines.current(system = MAC, isNativeAllowed = true, isHeadless = false)
        val hidden = DesktopEngines.current(system = MAC, isNativeAllowed = true, isHeadless = true)

        val isHere = System.getProperty("os.name").startsWith("Mac")
        shown.capabilities.isAvailable shouldBe isHere
        shown.capabilities.engine shouldBe "WebKit".takeIf { isHere }.orEmpty()
        hidden.capabilities.isAvailable shouldBe false
    }

    test("a system whose engine cannot be loaded here has none") {
        val here = System.getProperty("os.name")
        val others = listOf("Linux", "Windows").filterNot(here::startsWith)
        others.forEach { system ->
            val engine = DesktopEngines.current(system = system, isNativeAllowed = true, isHeadless = false)

            engine.capabilities.isAvailable shouldBe false
        }
    }
})
