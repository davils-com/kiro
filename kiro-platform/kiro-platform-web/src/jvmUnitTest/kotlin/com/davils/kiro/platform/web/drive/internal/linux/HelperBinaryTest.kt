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

package com.davils.kiro.platform.web.drive.internal.linux

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.shouldBe

private const val PATH: String = "java.library.path"
private const val ALLOWED: String = "kreate.jni.useLibraryPath"

class HelperBinaryTest : FunSpec({
    test("every name of a machine leads to its helper") {
        HelperBinary.resourceOf("amd64") shouldBe "/native/linux-x86_64/kiro-web-view"
        HelperBinary.resourceOf("x86_64") shouldBe "/native/linux-x86_64/kiro-web-view"
        HelperBinary.resourceOf("aarch64") shouldBe "/native/linux-aarch64/kiro-web-view"
        HelperBinary.resourceOf("arm64") shouldBe "/native/linux-aarch64/kiro-web-view"
    }

    test("the library path counts only while building") {
        val allowed = mapOf(PATH to "/a::/b", ALLOWED to "true")
        val released = mapOf(PATH to "/a:/b")

        HelperBinary.pathsOf(allowed::get) shouldBe listOf("/a/kiro-web-view", "/b/kiro-web-view")
        HelperBinary.pathsOf(released::get).shouldBeEmpty()
        HelperBinary.pathsOf { null }.shouldBeEmpty()
    }
})
