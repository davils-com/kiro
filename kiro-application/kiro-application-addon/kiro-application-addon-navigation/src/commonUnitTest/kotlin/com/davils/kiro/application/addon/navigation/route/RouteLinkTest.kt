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

package com.davils.kiro.application.addon.navigation.route

import com.davils.kiro.application.addon.navigation.Limits
import com.davils.kiro.application.addon.navigation.fixture.scalarTexts
import com.davils.kore.core.outcome.Outcome
import com.davils.kore.core.outcome.getOrNull
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldNotContain
import io.kotest.matchers.types.shouldBeInstanceOf
import io.kotest.property.Arb
import io.kotest.property.arbitrary.codepoints
import io.kotest.property.arbitrary.filter
import io.kotest.property.arbitrary.list
import io.kotest.property.arbitrary.map
import io.kotest.property.arbitrary.string
import io.kotest.property.checkAll

private const val LONGEST_VALUE: Int = 24
private const val MOST_SEGMENTS: Int = 6
private const val SHORT_VALUE: Int = 8
private const val LONGEST_SEGMENTS: Int = 4
private const val LONGEST_SEGMENT: Int = Limits.MAX_PATH_LENGTH / LONGEST_SEGMENTS - 1
private const val SECRET: String = "s3cr3t-value"

private const val BYTE_ORDER_MARK: Char = '\uFEFF'

private val values: Arb<String> = scalarTexts(1..SHORT_VALUE)
private val segmentValues: Arb<String> = values.filter { value ->
    val isPlain = value.none(Char::isISOControl) && !value.startsWith(BYTE_ORDER_MARK)
    value != "." && value != ".." && '/' !in value && '\\' !in value && isPlain
}
private val queryValues: Arb<String> = scalarTexts(0..SHORT_VALUE).filter { value ->
    value.none(Char::isISOControl) && !value.startsWith(BYTE_ORDER_MARK)
}
private val anyText: Arb<String> = Arb.string(0..LONGEST_VALUE * MOST_SEGMENTS, Arb.codepoints())
private val linkLike: Arb<String> = Arb.list(Arb.string(0..LONGEST_VALUE), 0..MOST_SEGMENTS).map { parts ->
    parts.joinToString(separator = "/", prefix = "/")
}

private fun isUnsafe(segment: String): Boolean {
    val isDots = segment == "." || segment == ".."
    val hasSeparator = segment.any { character -> character == '/' || character == '\\' || character.isISOControl() }
    return isDots || segment.isEmpty() || hasSeparator
}

private fun refusalOf(text: String): LinkRefusal? = (RouteLink.parse(text) as? Outcome.Failure)?.failure

private fun parsed(text: String): RouteLink = checkNotNull(RouteLink.parse(text).getOrNull())

class RouteLinkTest : FunSpec({
    context("parse") {
        test("reads the root") {
            val link = parsed("/")
            link.segments shouldBe emptyList()
            link.query shouldBe emptyMap()
            link.text shouldBe "/"
        }

        test("reads the segments and the query, decoded") {
            val link = parsed("/servers/a%20b?tab=logs&sort-by=%C3%A4")
            link.segments shouldBe listOf("servers", "a b")
            link.query shouldBe mapOf("tab" to "logs", "sort-by" to "ä")
        }

        test("writes a link in its canonical form") {
            parsed("/a%2a/!?z=1&a=%c3%a4").text shouldBe "/a%2A/%21?a=%C3%A4&z=1"
        }

        test("reads an empty value of the query") {
            parsed("/a?tab=").query shouldBe mapOf("tab" to "")
        }

        test("refuses what is too long before it reads it") {
            val segment = "a".repeat(LONGEST_SEGMENT)
            val longest = List(LONGEST_SEGMENTS) { segment }.joinToString(separator = "/", prefix = "/")
            refusalOf(longest) shouldBe null
            refusalOf("$longest#") shouldBe LinkRefusal.TooLong
        }

        test("refuses a canonical form beyond the limit") {
            val raw = "/" + List(Limits.MAX_PATH_SEGMENTS) { "!".repeat(LONGEST_VALUE) }.joinToString(separator = "/")
            refusalOf(raw) shouldBe LinkRefusal.TooLong
        }

        test("refuses hostile links with the rule they break") {
            mapOf(
                "servers" to LinkRefusal.NotAbsolute,
                "" to LinkRefusal.NotAbsolute,
                "/a//b" to LinkRefusal.EmptySegment,
                "/a/" to LinkRefusal.EmptySegment,
                "/.." to LinkRefusal.DotSegment,
                "/a/./b" to LinkRefusal.DotSegment,
                "/%2e%2E" to LinkRefusal.DotSegment,
                "/%2E" to LinkRefusal.DotSegment,
                "/a%2Fb" to LinkRefusal.EncodedSeparator,
                "/a%5cb" to LinkRefusal.EncodedSeparator,
                "/%00" to LinkRefusal.ControlCharacter,
                "/a?x=%00" to LinkRefusal.ControlCharacter,
                "/%C0%AE%C0%AE" to LinkRefusal.InvalidEncoding,
                "/%" to LinkRefusal.InvalidEscape,
                "/a b" to LinkRefusal.InvalidCharacter,
                "/a#top" to LinkRefusal.Fragment,
                "/a?" to LinkRefusal.InvalidQuery,
                "/a?x" to LinkRefusal.InvalidQuery,
                "/a?X=1" to LinkRefusal.InvalidQuery,
                "/a?x=1&" to LinkRefusal.InvalidQuery,
                "/a?%78=1" to LinkRefusal.InvalidQuery,
                "/a?x=1=2" to LinkRefusal.InvalidCharacter,
                "/a?x=a+b" to LinkRefusal.InvalidCharacter,
                "/a?x=1&x=2" to LinkRefusal.DuplicateQueryParameter,
            ).forEach { [text, refusal] -> refusalOf(text) shouldBe refusal }
        }

        test("refuses too many segments") {
            val most = "/a".repeat(Limits.MAX_PATH_SEGMENTS)
            refusalOf(most) shouldBe null
            refusalOf("$most/a") shouldBe LinkRefusal.TooManySegments
        }

        test("refuses too many query parameters") {
            val names = List(Limits.MAX_QUERY_PARAMETERS + 1) { index -> "p$index=1" }
            refusalOf("/?" + names.drop(1).joinToString(separator = "&")) shouldBe null
            refusalOf("/?" + names.joinToString(separator = "&")) shouldBe LinkRefusal.TooManyQueryParameters
        }

        test("refuses a value beyond the longest parameter") {
            val longest = "a".repeat(Limits.MAX_PARAMETER_LENGTH)
            refusalOf("/$longest") shouldBe null
            refusalOf("/${longest}a") shouldBe LinkRefusal.ParameterTooLong
            refusalOf("/?q=${longest}a") shouldBe LinkRefusal.ParameterTooLong
        }

        test("never throws for any text") {
            checkAll(anyText) { text -> RouteLink.parse(text).shouldBeInstanceOf<Outcome<RouteLink, LinkRefusal>>() }
            checkAll(linkLike) { text -> RouteLink.parse(text).shouldBeInstanceOf<Outcome<RouteLink, LinkRefusal>>() }
        }

        test("accepts only links whose decoded segments are safe") {
            checkAll(linkLike) { text ->
                val link = RouteLink.parse(text).getOrNull()
                val segments = link?.segments.orEmpty()
                segments.count(::isUnsafe) shouldBe 0
            }
        }
    }

    context("of") {
        test("reads back every link it writes") {
            val segmentLists = Arb.list(segmentValues, 0..MOST_SEGMENTS)
            checkAll(genA = segmentLists, genB = Arb.list(queryValues, 0..MOST_SEGMENTS)) { segments, query ->
                val pairs = query.mapIndexed { index, value -> "q$index" to value }.toMap()
                val link = checkNotNull(RouteLink.of(segments = segments, query = pairs).getOrNull())
                val read = parsed(link.text)
                read.segments shouldBe segments
                read.query shouldBe pairs
                read shouldBe link
            }
        }

        test("refuses what parse refuses") {
            RouteLink.of(listOf("a", "")).failure() shouldBe LinkRefusal.EmptySegment
            RouteLink.of(listOf("..")).failure() shouldBe LinkRefusal.DotSegment
            RouteLink.of(listOf("a/b")).failure() shouldBe LinkRefusal.EncodedSeparator
            RouteLink.of(listOf("a\u0000")).failure() shouldBe LinkRefusal.ControlCharacter
            RouteLink.of(listOf("a\uD800")).failure() shouldBe LinkRefusal.InvalidEncoding
            RouteLink.of(listOf("\uFEFFa")).failure() shouldBe LinkRefusal.InvalidEncoding
            RouteLink.of(emptyList(), mapOf("q" to "\uFEFF")).failure() shouldBe LinkRefusal.InvalidEncoding
            RouteLink.of(listOf("a\uFEFF"), mapOf("q" to "a\uFEFF")).getOrNull()?.text shouldBe
                "/a%EF%BB%BF?q=a%EF%BB%BF"
            RouteLink.of(List(Limits.MAX_PATH_SEGMENTS + 1) { "a" }).failure() shouldBe LinkRefusal.TooManySegments
            RouteLink.of(emptyList(), mapOf("Tab" to "a")).failure() shouldBe LinkRefusal.InvalidQuery
            val tooMany = List(Limits.MAX_QUERY_PARAMETERS + 1) { index -> "p$index" to "" }.toMap()
            RouteLink.of(emptyList(), tooMany).failure() shouldBe LinkRefusal.TooManyQueryParameters
        }
    }

    context("toString") {
        test("shows counts, never a value") {
            val link = parsed("/servers/$SECRET?token=$SECRET")
            link.toString() shouldBe "RouteLink(segments=2, query=1)"
            link.toString() shouldNotContain SECRET
        }
    }

    context("equality") {
        test("compares the canonical form") {
            parsed("/a%2a") shouldBe parsed("/a%2A")
            parsed("/a%2a").hashCode() shouldBe parsed("/a%2A").hashCode()
            (parsed("/a") == parsed("/b")) shouldBe false
        }
    }
})

private fun Outcome<RouteLink, LinkRefusal>.failure(): LinkRefusal? = (this as? Outcome.Failure)?.failure
