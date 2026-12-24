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

import com.davils.kiro.platform.web.policy.webPolicy
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import io.kotest.matchers.string.shouldStartWith

private fun patternsIn(filter: String): List<Regex> {
    val patterns = Regex("""url-filter":"([^"]*)"""").findAll(filter)
    val written = patterns.map { match -> match.groupValues[1].replace(oldValue = "\\u005c", newValue = "\\") }
    return written.map(::Regex).toList()
}

class ContentFilterTest : FunSpec({
    test("everything is blocked before anything is allowed") {
        val filter = ContentFilter.of(webPolicy { })

        filter shouldStartWith """[{"trigger":{"url-filter":".*"},"action":{"type":"block"}},"""
        filter shouldNotContain "https"
        filter shouldContain """{"url-filter":"^kiro://app/","if-top-url":["^kiro://app/"]}"""
        filter shouldContain """{"url-filter":"^kiro://text/","if-top-url":["^kiro://text/"]}"""
    }

    test("a dot in a host is a dot") {
        val policy = webPolicy {
            resources {
                allow("https://a.com")
                allow("https://*.b.com:81")
            }
        }
        val rules = patternsIn(ContentFilter.of(policy)).drop(1)

        fun passes(address: String): Boolean = rules.any { rule -> rule.containsMatchIn(address) }
        passes("https://a.com/x") shouldBe true
        passes("wss://a.com/x") shouldBe true
        passes("https://axcom/x") shouldBe false
        passes("https://a.com.evil.com/x") shouldBe false
        passes("https://evil.com/https://a.com/") shouldBe false
        passes("https://c.b.com:81/x") shouldBe true
        passes("https://b.com:81/x") shouldBe false
        passes("https://c.b.com/x") shouldBe false
    }

    test("a page needs no rule for what it loads to be opened") {
        val policy = webPolicy {
            pages { allow("https://a.com") }
            resources { allow("https://b.com") }
        }
        val rules = ContentFilter.of(policy).split("{\"trigger\":")
        val [forPages, forAll] = rules.partition { rule -> "document" in rule }
        val pages = forPages.joinToString("")
        val everything = forAll.joinToString("")

        pages shouldContain "https://a"
        pages shouldNotContain "https://b"
        everything shouldContain "https://b"
        everything shouldNotContain "https://a"
    }

    test("any secure origin leaves http out") {
        val filter = ContentFilter.of(webPolicy { resources { allowAnySecure() } })

        filter shouldContain "^https://"
        filter shouldNotContain "^http:"
    }
})
