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

package com.davils.kiro.ui.components.tagsinput

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe

private const val KOTLIN: String = "kotlin"
private const val WASM: String = "wasm"
private const val JVM: String = "jvm"
private const val COUNT: Int = 3

class TagEditorTest : FunSpec({
    val editor = TagEditor(TagsInputOptions())

    test("splits a text at the delimiter and at line breaks and drops what is blank") {
        editor.isSplit(text = KOTLIN, before = "") shouldBe false
        editor.isSplit(text = "kotlin,", before = KOTLIN) shouldBe true
        editor.isSplit(text = "kotlin\ncompose", before = "") shouldBe true
        editor.isSplit(text = "wasm,jv", before = "wasm,j") shouldBe false
        editor.pieces(" kotlin, compose ,,\nwasm\r\n") shouldContainExactly listOf(KOTLIN, "compose", WASM)
        TagEditor(TagsInputOptions(delimiter = ';')).pieces("a,b; c") shouldContainExactly listOf("a,b", "c")
    }

    test("takes new tags in their order and refuses the ones that are there already") {
        val (tags, refused) = editor.merged(tags = listOf(KOTLIN), pieces = listOf(WASM, KOTLIN, WASM, JVM))

        tags shouldContainExactly listOf(KOTLIN, WASM, JVM)
        refused shouldContainExactly listOf(KOTLIN, WASM)
    }

    test("refuses what is beyond the highest number and what the check does not take") {
        val limited = TagEditor(TagsInputOptions(max = 2, validate = { tag -> tag.length > 1 }))
        val (tags, refused) = limited.merged(tags = listOf(KOTLIN), pieces = listOf("a", WASM, JVM))

        tags shouldContainExactly listOf(KOTLIN, WASM)
        refused shouldContainExactly listOf("a", JVM)
    }

    test("steps back from the input to the last tag and forward out of the tags again") {
        editor.stepped(highlighted = null, count = COUNT, isForward = false) shouldBe 2
        editor.stepped(highlighted = 2, count = COUNT, isForward = false) shouldBe 1
        editor.stepped(highlighted = 0, count = COUNT, isForward = false) shouldBe 0
        editor.stepped(highlighted = 1, count = COUNT, isForward = true) shouldBe 2
        editor.stepped(highlighted = 2, count = COUNT, isForward = true) shouldBe null
        editor.stepped(highlighted = null, count = 0, isForward = false) shouldBe null
    }

    test("keeps the highlight in place after a tag was removed, or on the new last tag") {
        editor.afterRemoval(index = 0, count = COUNT) shouldBe 0
        editor.afterRemoval(index = 2, count = COUNT) shouldBe 1
        editor.afterRemoval(index = 0, count = 1) shouldBe null
        editor.merged(tags = emptyList(), pieces = emptyList()).second.shouldBeEmpty()
    }
})
