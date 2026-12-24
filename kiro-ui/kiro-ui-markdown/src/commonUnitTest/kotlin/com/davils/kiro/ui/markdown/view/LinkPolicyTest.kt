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

package com.davils.kiro.ui.markdown.view

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class LinkPolicyTest : FunSpec({
    context("the default policy") {
        listOf("https://a.b", "HTTP://a.b/c?d=e:f", "mailto:me@a.b").forEach { destination ->
            test("allows $destination") {
                LinkPolicy.Default.allows(destination) shouldBe true
            }
        }

        listOf(
            "javascript:alert(1)",
            "JaVaScRiPt:alert(1)",
            "java\nscript:alert(1)",
            "data:text/html,x",
            "file:///etc/passwd",
            "vbscript:x",
            "//evil.example",
            "guide.md",
            "?a:b",
            "",
        ).forEach { destination ->
            test("refuses ${destination.trim()}") {
                LinkPolicy.Default.allows(destination) shouldBe false
            }
        }
    }

    context("a policy with relative addresses") {
        val policy = LinkPolicy(schemes = setOf("https"), isRelativeAllowed = true)

        listOf("guide.md", "../guide.md", "/start", "/", "?a:b", "a").forEach { destination ->
            test("allows $destination") {
                policy.allows(destination) shouldBe true
            }
        }

        listOf("//evil.example", """\\evil.example""", """/\evil.example""", "http://a.b", "").forEach { destination ->
            test("refuses $destination") {
                policy.allows(destination) shouldBe false
            }
        }
    }
})
