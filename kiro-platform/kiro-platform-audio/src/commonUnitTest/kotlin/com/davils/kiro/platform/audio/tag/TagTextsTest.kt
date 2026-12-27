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

package com.davils.kiro.platform.audio.tag

import com.davils.kiro.platform.audio.tag.internal.TagTexts
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.comparables.shouldBeLessThan
import io.kotest.matchers.shouldBe
import kotlin.time.Duration.Companion.seconds
import kotlin.time.measureTime

class TagTextsTest : FunSpec({
    test("only the four values of the loudness are kept") {
        val texts = TagTexts()
        val count = 100
        repeat(count) { index -> texts.addNamed(name = "REPLAYGAIN_$index", text = "1.0") }
        texts.addNamed(name = "REPLAYGAIN_REFERENCE_LOUDNESS", text = "89.0 dB")
        texts.isEmpty shouldBe true
        texts.addNamed(name = "ReplayGain_Track_Gain", text = " -3.5 dB")
        texts.build().gain shouldBe ReplayGain(track = -3.5f)
    }

    test("a long name costs no more than its length") {
        val name = "\u00DF".repeat(512 * 1024)
        val texts = TagTexts()
        measureTime { texts.addNamed(name = name, text = "A") } shouldBeLessThan 5.seconds
        texts.isEmpty shouldBe true
    }
})
