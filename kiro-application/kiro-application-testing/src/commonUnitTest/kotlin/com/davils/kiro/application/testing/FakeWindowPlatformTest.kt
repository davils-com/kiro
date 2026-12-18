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

package com.davils.kiro.application.testing

import com.davils.kiro.application.addon.navigation.route.RouteLink
import com.davils.kore.core.outcome.getOrNull
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class FakeWindowPlatformTest : FunSpec({
    context("a fake window platform") {
        test("stands for the desktop by default and records the links it opened") {
            val platform = FakeWindowPlatform()
            val link = checkNotNull(RouteLink.of(listOf("servers", "3")).getOrNull())

            platform.isMultiWindow shouldBe true
            platform.openExternal(link) shouldBe true
            platform.links.value shouldBe listOf(link)
            platform.toString() shouldBe "FakeWindowPlatform(isMultiWindow=true, links=1)"
        }

        test("stands for a browser that refuses to open a tab") {
            val platform = FakeWindowPlatform(isMultiWindow = false, isOpeningExternal = false)
            val link = checkNotNull(RouteLink.of(listOf("servers")).getOrNull())

            platform.isMultiWindow shouldBe false
            platform.openExternal(link) shouldBe false
            platform.links.value shouldBe listOf(link)
        }
    }
})
