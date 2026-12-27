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

package com.davils.kiro.platform.audio.output.internal.windows

import com.davils.kiro.platform.audio.signal.internal.Speaker
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private val masks: List<Int> = listOf(0x4, 0x3, 0x7, 0x33, 0x37, 0x3F, 0x70F, 0x63F)

class SpeakerPlacesTest : FunSpec({
    test("every layout names the places Windows knows, one for each channel") {
        List(masks.size) { index -> SpeakerPlaces.of(index + 1) } shouldBe masks
        List(masks.size) { index -> masks[index].countOneBits() } shouldBe List(masks.size) { index -> index + 1 }
    }

    test("the channels lie in the order of the places, as Windows wants them") {
        masks.indices.map { index -> Speaker.of(index + 1) }.forEach { speakers ->
            speakers shouldBe speakers.sortedBy { speaker -> Speaker.entries.indexOf(speaker) }
        }
    }
})
