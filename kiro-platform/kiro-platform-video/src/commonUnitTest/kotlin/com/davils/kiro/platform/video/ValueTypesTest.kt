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

package com.davils.kiro.platform.video

import com.davils.kiro.platform.video.caption.Caption
import com.davils.kiro.platform.video.caption.CaptionPlace
import com.davils.kiro.platform.video.fixture.ValueSamples
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.string.shouldStartWith
import kotlin.time.Duration.Companion.seconds

class ValueTypesTest : FunSpec({
    context("every value type") {
        ValueSamples.all.forEach { sample ->
            test("${sample.name} equals its copy and differs from a copy with a changed value") {
                sample.copy shouldBe sample.value
                sample.copy.hashCode() shouldBe sample.value.hashCode()
                sample.changed shouldNotBe sample.value
                sample.value shouldNotBe Any()
            }

            test("${sample.name} describes itself by its name and values") {
                sample.value.toString() shouldStartWith sample.name
                sample.changed.toString() shouldStartWith sample.name
            }
        }
    }

    test("a value outside its range is refused") {
        shouldThrow<IllegalArgumentException> { VideoSize(width = 0, height = 1) }
        shouldThrow<IllegalArgumentException> { VideoSize(width = 1, height = 20_000) }
        shouldThrow<IllegalArgumentException> { CaptionPlace(top = 2f) }
        shouldThrow<IllegalArgumentException> { Caption(start = 2.seconds, end = 1.seconds, spans = emptyList()) }
    }

    test("a size fits into bounds, keeps its shape and is never enlarged") {
        val size = VideoSize(width = 1_920, height = 1_080)
        size.within(VideoSize(width = 640, height = 640)) shouldBe VideoSize(width = 640, height = 360)
        size.within(VideoSize(width = 4_000, height = 4_000)) shouldBe size
        VideoSize(width = 1_000, height = 1).within(VideoSize(width = 10, height = 10)) shouldBe
            VideoSize(width = 10, height = 1)
    }
})
