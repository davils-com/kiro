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

package com.davils.kiro.platform.foreign.macos

import com.davils.kiro.platform.foreign.isMacosSystemTest
import com.davils.kore.core.annotation.DavilsInternal
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldNotContain

private const val UNNAMED: Long = 4

private const val BUNDLE: String = "/Applications/Plant.app"

class LoginItemsTest : FunSpec({
    test("the numbers of the statuses are those of SMAppService.h") {
        LoginItemStatus.entries.map { status -> status.code } shouldBe List(LoginItemStatus.entries.size) { index ->
            index.toLong()
        }
        LoginItemStatus.of(code = LoginItemStatus.RequiresApproval.code) shouldBe LoginItemStatus.RequiresApproval
        LoginItemStatus.of(code = UNNAMED) shouldBe null
    }

    test("the fake registers, waits for an approval, removes and refuses") {
        val items = FakeLoginItems()
        items.bundle() shouldBe BUNDLE
        items.register() shouldBe true
        items.status() shouldBe LoginItemStatus.Enabled
        items.unregister() shouldBe true
        items.status() shouldBe LoginItemStatus.NotRegistered
        items.isApprovalRequired = true
        items.register() shouldBe true
        items.status() shouldBe LoginItemStatus.RequiresApproval
        items.isRefusing = true
        items.register() shouldBe false
        items.unregister() shouldBe false
        items.registered shouldBe 2
        items.unregistered shouldBe 1
        items.toString() shouldNotContain "Plant"
    }

    test("the fake answers nothing below macOS 13") {
        val items = FakeLoginItems(bundlePath = null, current = null)
        items.bundle() shouldBe null
        items.register() shouldBe false
        items.unregister() shouldBe false
        items.toString() shouldBe "FakeLoginItems(status=unavailable, registered=0, unregistered=0)"
    }

    test("without native access the binding answers nothing") {
        val items = ServiceManagement(isNativeAllowed = false)
        items.bundle() shouldBe null
        items.status() shouldBe null
        items.register() shouldBe false
        items.unregister() shouldBe false
        "$items" shouldBe "ServiceManagement"
    }

    test("a test of the JVM runs from no bundle, so it never touches a real login item")
        .config(enabled = isMacosSystemTest) {
            ServiceManagement(isNativeAllowed = true).bundle() shouldBe null
        }
})
