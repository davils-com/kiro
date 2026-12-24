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

import com.davils.kiro.platform.video.VideoFailureReason
import com.davils.kiro.platform.video.fixture.CaptionFiles
import com.davils.kiro.platform.video.fixture.FakeSource
import com.davils.kore.core.outcome.getOrNull
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.shouldBe
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

private const val TOO_LONG: Int = 8 * 1024 * 1024 + 1
private const val VOICE: String = "Ann Lee"
private const val MANY_LINES: Int = 200_000

class CaptionsTest : FunSpec({
    test("WebVTT has times, names, notes and styles") {
        val [first, last] = CaptionFiles.read(CaptionFiles.WEB).all
        first shouldBe Caption(start = 1_500.milliseconds, end = 2.seconds, spans = listOf(CaptionSpan("Hello\nthere")))
        last.text shouldBe "Up"
        last.start shouldBe 60.minutes
        last.place shouldBe CaptionPlace(top = 0.1f, start = 0.25f, align = CaptionAlign.End)
    }

    test("SubRip has numbers, commas and places, also from a Windows computer") {
        val text = CaptionFiles.SUB
        val windows = "\uFEFF" + text.replace(oldValue = "\n", newValue = "\r\n")
        val captions = CaptionFiles.read(text)
        CaptionFiles.read(windows) shouldBe captions
        val [up, left, right] = captions.all
        up.spans shouldBe listOf(CaptionSpan(text = "Up", isItalic = true), CaptionSpan(" "), CaptionSpan("here"))
        up.place shouldBe CaptionPlace(top = 0f)
        left.place shouldBe CaptionPlace(top = 0.45f, align = CaptionAlign.Start)
        right.place shouldBe CaptionPlace(align = CaptionAlign.End)
    }

    test("marks, voices and entities make spans") {
        val voiced = CaptionFiles.single("<v.loud Ann Lee>Is <b>this <u>it</b></u>?</v>")
        voiced.spans shouldBe listOf(
            CaptionSpan(text = "Is ", voice = VOICE),
            CaptionSpan(text = "this ", isBold = true, voice = VOICE),
            CaptionSpan(text = "it", isBold = true, isUnderlined = true, voice = VOICE),
            CaptionSpan(text = "?", voice = VOICE),
        )
        val plain = CaptionFiles.single("1 &lt; 2 &amp; <c.red>3 > 2</c> &unknown; <00:01.000>x <")
        plain.spans.map(CaptionSpan::text) shouldBe listOf("1 < 2 & ", "3 > 2", " &unknown; ", "x <")
        CaptionFiles.single("<v>Who</v>").spans shouldBe listOf(CaptionSpan("Who"))
    }

    test("a caption that breaks the rules is left out") {
        val times = listOf(
            "00:02.000 --> 00:01.000",
            "00:01 --> 00:02.000",
            "00:61.000 --> 00:62.000",
            "1.000 --> 2.000",
            "00:01.00 --> 00:02.00",
            "xx:01.000 --> 00:02.000",
            "00:01.000 -->",
            "1:2:3:01.000 --> 00:02.000",
        )
        val kept = listOf("Lost", "", CaptionFiles.TIME, "Kept").joinToString(separator = "\n")
        times.forEach { time ->
            val captions = CaptionFiles.read(CaptionFiles.of(text = kept, time = time))
            val [caption] = captions.all
            caption.text shouldBe "Kept"
        }
    }

    test("settings nobody understands leave the caption where it is") {
        val settings = "align:nowhere line:-1 position:300% size:80% region:a line line:x%"
        CaptionFiles.single(text = "Here", settings = settings).place shouldBe CaptionPlace()
        CaptionFiles.single(text = "Here", settings = "line:3").place shouldBe CaptionPlace(top = 0.2f)
        val unknown = """{\anx}Here"""
        CaptionFiles.single(unknown).text shouldBe unknown
    }

    test("the captions of a moment are found, also long ones below later ones") {
        val times = listOf(5 to 6, 0 to 10, 2 to 3, 20 to 21)
        val captions = Captions(
            times.map { [start, end] ->
                Caption(start = start.seconds, end = end.seconds, spans = listOf(CaptionSpan("$start")))
            },
        )
        val moments = mapOf(
            0.seconds to listOf("0"),
            2_500.milliseconds to listOf("0", "2"),
            3.seconds to listOf("0"),
            5.seconds to listOf("0", "5"),
            10.seconds to emptyList(),
            20.seconds to listOf("20"),
            21.seconds to emptyList(),
        )
        captions.all.map(Caption::text) shouldBe listOf("0", "2", "5", "20")
        moments.forEach { [moment, texts] ->
            val found = captions.at(moment)
            found.map(Caption::text) shouldBe texts
        }
        val none = Captions(emptyList())
        none.at(1.seconds).shouldBeEmpty()
    }

    test("a text without captions is no caption file, unless it says so") {
        listOf("Hello", "", "WEBVTTX").forEach { text ->
            CaptionFiles.reasonOf(text) shouldBe VideoFailureReason.UnknownFormat
        }
        val empty = CaptionFiles.read("WEBVTT")
        empty.all.shouldBeEmpty()
    }

    test("a file is read as UTF-8, closed, and refused when it is too long, damaged or gone") {
        val greeting = "Grüße"
        val text = CaptionFiles.of(greeting)
        val good = text.encodeToByteArray()
        val file = FakeSource(good)
        captionsOf(file).getOrNull() shouldBe CaptionFiles.read(text)
        file.closed shouldBe 1
        CaptionFiles.reasonOf(FakeSource(ByteArray(TOO_LONG))) shouldBe VideoFailureReason.TooLarge
        CaptionFiles.reasonOf(FakeSource(good + -1)) shouldBe VideoFailureReason.Damaged
        CaptionFiles.reasonOf(FakeSource(content = good, limit = 0)) shouldBe VideoFailureReason.Unreadable
    }

    test("a file that does not say how long it is is read to its end") {
        val long = CaptionFiles.of("Hello") + "\n".repeat(MANY_LINES)
        val file = FakeSource(content = long.encodeToByteArray(), isMeasured = false)
        captionsOf(file).getOrNull() shouldBe CaptionFiles.read(long)
        val endless = FakeSource(content = ByteArray(TOO_LONG), isMeasured = false)
        CaptionFiles.reasonOf(endless) shouldBe VideoFailureReason.TooLarge
        val broken = FakeSource(content = ByteArray(TOO_LONG), limit = TOO_LONG / 2, isMeasured = false)
        CaptionFiles.reasonOf(broken) shouldBe VideoFailureReason.Unreadable
    }
})
