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

package com.davils.kiro.ui.ai.transcription

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlin.time.Duration.Companion.seconds

private val segments: List<TranscriptSegment> = listOf(
    TranscriptSegment(start = 0.seconds, end = 4.seconds, text = "Welcome"),
    TranscriptSegment(start = 4.seconds, end = 9.seconds, text = "Agenda"),
    TranscriptSegment(start = 12.seconds, end = 20.seconds, text = "Numbers"),
)

class SegmentLocatorTest : FunSpec({
    val locator = SegmentLocator(segments)

    test("find the segment that holds a time") {
        locator.indexAt(0.seconds) shouldBe 0
        locator.indexAt(5.seconds) shouldBe 1
        locator.indexAt(19.seconds) shouldBe 2
    }

    test("hand a time on a border to the segment that starts there") {
        locator.indexAt(4.seconds) shouldBe 1
    }

    test("find none in a pause, before the first and after the last segment") {
        locator.indexAt(10.seconds) shouldBe -1
        locator.indexAt((-1).seconds) shouldBe -1
        locator.indexAt(20.seconds) shouldBe -1
    }

    test("find the longer of two segments that overlap once the shorter has ended") {
        val overlapping = SegmentLocator(
            listOf(
                TranscriptSegment(start = 0.seconds, end = 20.seconds, text = "Speech"),
                TranscriptSegment(start = 4.seconds, end = 9.seconds, text = "Question"),
                TranscriptSegment(start = 10.seconds, end = 12.seconds, text = "Answer"),
            ),
        )

        overlapping.indexAt(5.seconds) shouldBe 1
        overlapping.indexAt(9.seconds) shouldBe 0
        overlapping.indexAt(15.seconds) shouldBe 0
        overlapping.indexAt(20.seconds) shouldBe -1
    }

    test("find none in an empty transcript") {
        SegmentLocator(emptyList()).indexAt(1.seconds) shouldBe -1
    }
})
