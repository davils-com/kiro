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
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe

private const val WASM: String = "wasm"
private const val JVM: String = "jvm"
private const val JS: String = "js"

class TagSessionTest : FunSpec({
    test("keeps what is typed until the delimiter or Enter turns it into a tag") {
        val subject = TagHarness(initial = emptyList())

        subject.act { typed("kot") }
        subject.session.text shouldBe "kot"
        subject.act { typed("kotlin,") }
        subject.act { typed(WASM) }
        subject.act { submit() } shouldBe true
        subject.act { submit() } shouldBe false

        subject.held shouldContainExactly listOf("kotlin", WASM)
        subject.session.text shouldBe ""
        subject.session.said shouldBe "Added: wasm"
    }

    test("splits a pasted text into tags and says all of them at once") {
        val subject = TagHarness(initial = listOf(JVM))

        subject.act { typed("kotlin, wasm\njs") }

        subject.held shouldContainExactly listOf(JVM, "kotlin", WASM, JS)
        subject.session.said shouldBe "Added: kotlin, wasm, js"
    }

    test("leaves a refused tag in the input and says that it was not added") {
        val subject = TagHarness(initial = listOf(JVM), options = TagsInputOptions(max = 2))

        subject.act { typed(JVM) }
        subject.act { submit() } shouldBe true
        subject.session.text shouldBe JVM
        subject.session.said shouldBe "Not added: jvm"
        subject.act { typed("js,wasm") }

        subject.held shouldContainExactly listOf(JVM, JS)
        subject.session.text shouldBe WASM
        subject.session.said shouldBe "Added: js. Not added: wasm"
    }

    test("keeps every tag of a pasted text that found no place and lets it be corrected") {
        val subject = TagHarness(initial = listOf(JVM), options = TagsInputOptions(max = 2))

        subject.act { typed("jvm,js,wasm,native") }
        subject.held shouldContainExactly listOf(JVM, JS)
        subject.session.text shouldBe "wasm,native"
        subject.session.said shouldBe "Added: js. Not added: jvm, wasm, native"
        subject.act { remove(index = 0) }
        subject.act { typed("wasm,nativ") }
        subject.held shouldContainExactly listOf(JS)
        subject.session.text shouldBe "wasm,nativ"
        subject.act { submit() } shouldBe true

        subject.held shouldContainExactly listOf(JS, WASM)
        subject.session.text shouldBe "nativ"
    }

    test("highlights the last tag on Backspace in the empty input and removes it on the next one") {
        val subject = TagHarness(initial = listOf(JVM, JS))

        subject.act { typed("x") }
        subject.act { erase() } shouldBe false
        subject.act { typed("") }
        subject.act { erase() } shouldBe true
        subject.session.highlighted shouldBe 1
        subject.held shouldContainExactly listOf(JVM, JS)
        subject.act { erase() } shouldBe true

        subject.held shouldContainExactly listOf(JVM)
        subject.session.highlighted shouldBe null
        subject.session.said shouldBe "Removed: js"
    }

    test("moves the highlight through the tags, removes the highlighted one and lets go of it") {
        val subject = TagHarness(initial = listOf(JVM, JS, WASM))

        subject.act { step(isForward = true) } shouldBe false
        subject.act { delete() } shouldBe false
        subject.act { step(isForward = false) } shouldBe true
        subject.act { step(isForward = false) } shouldBe true
        subject.session.highlighted shouldBe 1
        subject.act { delete() } shouldBe true
        subject.held shouldContainExactly listOf(JVM, WASM)
        subject.session.highlighted shouldBe 1
        subject.act { step(isForward = true) } shouldBe true
        subject.session.highlighted shouldBe null
        subject.act { step(isForward = false) } shouldBe true
        subject.act { release() } shouldBe true
        subject.act { release() } shouldBe false
    }

    test("does not step back into the tags while a text is typed, and typing lets go of the highlight") {
        val subject = TagHarness(initial = listOf(JVM))

        subject.act { typed("x") }
        subject.act { step(isForward = false) } shouldBe false
        subject.act { typed("") }
        subject.act { step(isForward = false) } shouldBe true
        subject.act { typed("y") }

        subject.session.highlighted shouldBe null
    }

    test("removes one tag by its place and all of them at once") {
        val subject = TagHarness(initial = listOf(JVM, JS, WASM))

        subject.act { remove(index = 0) }
        subject.held shouldContainExactly listOf(JS, WASM)
        subject.session.said shouldBe "Removed: jvm"
        subject.act { remove(index = 9) }
        subject.held shouldContainExactly listOf(JS, WASM)
        subject.act { clear() }

        subject.held shouldBe emptyList()
        subject.session.said shouldBe "All tags removed"
    }
})
