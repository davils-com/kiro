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

package com.davils.kiro.platform.audio.decode

import com.davils.kiro.platform.audio.AudioCodec
import com.davils.kiro.platform.audio.AudioContainer
import com.davils.kiro.platform.audio.fixture.Sounds
import com.davils.kiro.platform.audio.fixture.TagBytes
import com.davils.kiro.platform.audio.fixture.Waves
import com.davils.kiro.platform.audio.tag.AudioTag
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class PackedFlacTest : FunSpec({
    test("FLAC in Ogg has the samples of FLAC alone") {
        val packed = Sounds.of("packed.oga")
        packed.info.container shouldBe AudioContainer.Ogg
        packed.info.codec shouldBe AudioCodec.Flac
        packed.samples.toList() shouldBe Sounds.of("plain.flac").samples.toList()
    }

    test("a tag in front of an MP3 gives its texts and changes no sample") {
        val tag = TagBytes.tag(version = 4, body = TagBytes.frame("TIT2", TagBytes.text("Title")))
        val sound = Waves.decoded(Waves.sourceOf(tag + Sounds.bytesOf("joint.mp3")))
        sound.info.tags[AudioTag.Title] shouldBe "Title"
        sound.samples.toList() shouldBe Sounds.of("joint.mp3").samples.toList()
    }
})
