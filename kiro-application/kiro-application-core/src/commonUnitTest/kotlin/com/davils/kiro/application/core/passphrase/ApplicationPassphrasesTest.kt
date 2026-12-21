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
package com.davils.kiro.application.core.passphrase

import com.davils.kaddon.core.addon.AddonId
import com.davils.kaddon.core.addon.createAddon
import com.davils.kiro.application.core.Application
import com.davils.kiro.application.core.fixture.studio
import com.davils.kiro.application.core.kontext.fixture.withScope
import com.davils.kore.core.outcome.failureOrNull
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

private val Request: PassphraseRequest = PassphraseRequest(purpose = PassphrasePurpose.Create, minimumLength = 12)

private suspend fun Application.asked(): PassphraseAnswer {
    val prompt = host.addons.find(AddonId("com.davils.kiro.application"), PassphrasePrompt::class)
    return prompt.shouldNotBeNull().ask(Request)
}

class ApplicationPassphrasesTest : FunSpec({
    context("the question for a passphrase") {
        test("goes to the prompt an addon brings") {
            withScope { scope ->
                val asked = mutableListOf<PassphraseRequest>()
                val prompt = PassphrasePrompt { request ->
                    asked += request
                    PassphraseAnswer.Given("a".toCharArray())
                }
                val addon = createAddon(id = "com.acme.prompt") {
                    extend(ApplicationPassphrases, prompt)
                    start { prompt }
                }
                val application = studio(scope) { kaddon { install(addon) } }
                application.start().failureOrNull() shouldBe null
                application.asked().toString() shouldBe "Given"
                asked shouldBe listOf(Request)
                val _ = application.stop()
            }
        }

        test("has no answer without one") {
            withScope { scope ->
                val application = studio(scope) {}
                application.start().failureOrNull() shouldBe null
                application.asked() shouldBe PassphraseAnswer.Unavailable
                val _ = application.stop()
            }
        }

        test("compares and shows itself") {
            Request shouldBe PassphraseRequest(purpose = PassphrasePurpose.Create, minimumLength = 12)
            Request.hashCode() shouldBe PassphraseRequest(PassphrasePurpose.Create, minimumLength = 12).hashCode()
            Request shouldNotBe PassphraseRequest(PassphrasePurpose.Unlock)
            "$Request" shouldBe "PassphraseRequest(purpose=Create, minimumLength=12, attempt=1)"
            "${PassphraseAnswer.Cancelled} ${PassphraseAnswer.Unavailable}" shouldBe "Cancelled Unavailable"
            shouldThrow<IllegalArgumentException> { PassphraseRequest(PassphrasePurpose.Unlock, minimumLength = 0) }
            shouldThrow<IllegalArgumentException> { PassphraseRequest(PassphrasePurpose.Unlock, attempt = 0) }
        }
    }
})
