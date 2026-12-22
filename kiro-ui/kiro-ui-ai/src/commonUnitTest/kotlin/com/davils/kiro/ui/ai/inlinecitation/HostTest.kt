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

package com.davils.kiro.ui.ai.inlinecitation

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val EVIL: String = "evil.example"
private const val KOTLIN: String = "kotlinlang.org"

class HostTest : FunSpec({
    test("leaves out the scheme, a leading www, the path, the query and the fragment") {
        hostOf(address = "https://www.kotlinlang.org/docs/home.html") shouldBe KOTLIN
        hostOf(address = "https://kotlinlang.org?q=1") shouldBe KOTLIN
        hostOf(address = "http://kotlinlang.org#top").shouldBe(expected = KOTLIN)
        hostOf(address = "kotlinlang.org/docs").shouldBe(expected = KOTLIN)
    }

    test("leaves out the user and the port and keeps an address in brackets") {
        hostOf(address = "ftp://anna@files.example.com:2121/a") shouldBe "files.example.com"
        hostOf(address = "http://[::1]:8080/") shouldBe "::1"
    }

    test("names the host a browser opens, not one an address pretends to have") {
        hostOf(address = "https://evil.example\\@bank.example/") shouldBe EVIL
        hostOf(address = "https:\\\\evil.example") shouldBe EVIL
        hostOf(address = "evil.example/?next=https://bank.example") shouldBe EVIL
    }

    test("is empty for an address without a host") {
        hostOf(address = "") shouldBe ""
        hostOf(address = "file:///home/notes.txt") shouldBe ""
    }
})
