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
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class PackageIdentityTest : FunSpec({
    test("the fake answers what a test sets") {
        val identity = FakePackageIdentity()
        identity.isPackaged() shouldBe false
        identity.hasIdentity = true
        identity.isPackaged() shouldBe true
        "$identity" shouldBe "FakePackageIdentity(hasIdentity=true)"
    }

    test("without native access the binding does not tell") {
        val identity = WindowsPackageIdentity(isNativeAllowed = false)
        identity.isPackaged() shouldBe null
        "$identity" shouldBe "WindowsPackageIdentity"
    }

    test("a test of the JVM runs without a package identity").config(enabled = isWindowsSystemTest) {
        WindowsPackageIdentity(isNativeAllowed = true).isPackaged() shouldBe false
    }
})
