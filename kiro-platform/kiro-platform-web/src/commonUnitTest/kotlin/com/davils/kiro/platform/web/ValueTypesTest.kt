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

package com.davils.kiro.platform.web

import com.davils.kiro.platform.web.address.WebOrigin
import com.davils.kiro.platform.web.bridge.WebBridge
import com.davils.kiro.platform.web.bridge.webBridge
import com.davils.kiro.platform.web.engine.WebOptions
import com.davils.kiro.platform.web.fixture.ValueSamples
import com.davils.kiro.platform.web.page.WebContent
import com.davils.kiro.platform.web.page.WebDialog
import com.davils.kiro.platform.web.page.WebDialogKind
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.string.shouldNotContain
import io.kotest.matchers.string.shouldStartWith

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
            }
        }
    }

    test("a bridge has one handler for a name a page can write") {
        shouldThrow<IllegalArgumentException> { webBridge { on("") { "" } } }
        shouldThrow<IllegalArgumentException> { webBridge { on("a\nb") { "" } } }
        shouldThrow<IllegalArgumentException> {
            webBridge {
                on("a") { "" }
                on("a") { "" }
            }
        }
        webBridge { on("a") { "" } }.names shouldBe setOf("a")
        WebBridge.None.toString() shouldBe "WebBridge(names=[])"
        WebOptions().toString() shouldStartWith "WebOptions"
    }

    test("a dialog does not write what a page says into a log") {
        val dialog = WebDialog(
            kind = WebDialogKind.Message,
            origin = WebOrigin.Text,
            text = "secret",
            suggestion = "",
            onAnswer = {},
        )

        dialog.toString() shouldNotContain "secret"
        WebContent.of("nonsense").shouldBeNull()
    }

    test("a dialog that is silenced is refused as well") {
        val heard = mutableListOf<String?>()
        val dialog = WebDialog(
            kind = WebDialogKind.Input,
            origin = null,
            text = "?",
            suggestion = "me",
            isRepeated = true,
            onSilence = { heard += "silent" },
            onAnswer = heard::add,
        )

        dialog.silence()

        heard shouldBe listOf("silent", null)
        dialog.toString() shouldBe "WebDialog(kind=Input, origin=none)"
    }
})
