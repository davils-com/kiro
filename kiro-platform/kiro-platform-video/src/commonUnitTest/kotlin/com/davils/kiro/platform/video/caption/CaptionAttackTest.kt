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

package com.davils.kiro.platform.video.caption

import com.davils.kiro.platform.video.Limits
import com.davils.kiro.platform.video.VideoFailureReason
import com.davils.kiro.platform.video.fixture.CaptionFiles
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.comparables.shouldBeLessThan
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeSameInstanceAs
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds
import kotlin.time.measureTime

private const val MANY: Int = 300_000

class CaptionAttackTest : FunSpec({
    listOf("<", "<b>", "<b>x</b>", "&", ">", "x\n").forEach { piece ->
        test("a caption of nothing but '${piece.trim()}' is read in time") {
            val text = CaptionFiles.of(piece.repeat(MANY))
            measureTime { CaptionFiles.read(text) } shouldBeLessThan 5.seconds
        }
    }

    test("a caption has a limited number of spans and a file a limited number of captions") {
        CaptionFiles.single("<b>x</b>".repeat(MANY)).spans.size shouldBe Limits.SPANS
        val text = "WEBVTT\n\n" + "${CaptionFiles.TIME}\n\n".repeat(MANY)
        CaptionFiles.reasonOf(text) shouldBe VideoFailureReason.TooLarge
    }

    test("a voice with a name without end is cut and kept once for all its spans") {
        val caption = CaptionFiles.single("<v ${"a".repeat(MANY)}>" + "x<b>y</b>".repeat(MANY))
        val voices = caption.spans.map(CaptionSpan::voice)
        voices.size shouldBe Limits.SPANS
        voices.first()?.length shouldBe Limits.VOICE
        voices.drop(1).forEach { voice -> voice shouldBeSameInstanceAs voices.first() }
    }

    test("of very many captions at one moment only the last ones are shown") {
        val count = Limits.CAPTIONS
        val captions = Captions(
            List(count) { index ->
                Caption(start = index.milliseconds, end = 1.hours, spans = listOf(CaptionSpan("$index")))
            },
        )
        val shown = captions.at(30.minutes)
        shown.map(Caption::text) shouldBe List(Limits.SHOWN) { index -> "${count - Limits.SHOWN + index}" }
        measureTime { repeat(MANY) { captions.at(30.minutes) } } shouldBeLessThan 5.seconds
    }
})
