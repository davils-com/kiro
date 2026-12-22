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
package com.davils.kiro.application.addon.secret.guard.internal

import com.davils.kiro.application.core.passphrase.PassphraseAnswer
import com.davils.kiro.application.core.passphrase.PassphrasePurpose
import com.davils.kiro.application.core.passphrase.PassphraseRequest
import com.davils.knot.platform.OperatingSystem
import io.kotest.assertions.nondeterministic.eventually
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.withTimeoutOrNull
import java.util.concurrent.CompletableFuture
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

private const val STUDIO: String = "studio"

private suspend fun askedFor(purpose: PassphrasePurpose, vararg lines: String?): Pair<PassphraseAnswer, List<String>> {
    val left = lines.toMutableList()
    val shown = mutableListOf<String>()
    val prompt = ConsolePrompt(
        service = STUDIO,
        read = { text ->
            shown += text
            left.removeFirst()?.toCharArray()
        },
    )
    return prompt.ask(PassphraseRequest(purpose = purpose, minimumLength = 12)) to shown
}

private fun textOf(answer: PassphraseAnswer): String? =
    (answer as? PassphraseAnswer.Given)?.run { characters.concatToString() }

class ConsolePromptTest : FunSpec({
    context("the console") {
        test("asks once for a passphrase and twice for a new one") {
            val [known, once] = askedFor(PassphrasePurpose.Unlock, "a")
            textOf(known) shouldBe "a"
            once shouldBe listOf("Passphrase for the secrets of studio: ")
            val [new, twice] = askedFor(PassphrasePurpose.Create, "a", "a")
            textOf(new) shouldBe "a"
            twice.first() shouldBe "New passphrase for the secrets of studio with at least 12 characters: "
        }

        test("takes nothing when the two differ or the user ends it") {
            textOf(askedFor(PassphrasePurpose.Create, "a", "b").first) shouldBe ""
            textOf(askedFor(PassphrasePurpose.Create, "a", null).first) shouldBe ""
            askedFor(PassphrasePurpose.Unlock, null).first shouldBe PassphraseAnswer.Cancelled
        }

        test("does not hold the one who gave up, and wipes what is entered afterwards") {
            val entered = CompletableFuture<CharArray>()
            val prompt = ConsolePrompt(service = STUDIO, read = { _ -> entered.get() })
            withTimeoutOrNull(50.milliseconds) {
                prompt.ask(PassphraseRequest(PassphrasePurpose.Unlock))
            } shouldBe null
            val late = "late".toCharArray()
            val _ = entered.complete(late)
            eventually(5.seconds) { late.all { character -> character == Char(0) } shouldBe true }
        }

        test("is not asked when there is none") {
            ConsolePrompt.of(service = STUDIO, console = null) shouldBe null
        }
    }

    context("the keys of a system") {
        test("come from its keychain, and tell when the native access is missing") {
            val found = OperatingSystem.entries.associateWith { system ->
                val keys = keysOf(system = system, isNativeAllowed = false, service = STUDIO)
                keys.keychain?.toString() to keys.isObstructed
            }
            found shouldBe mapOf(
                OperatingSystem.Linux to ("LinuxKeychain" to false),
                OperatingSystem.MacOs to ("MacosKeychain" to true),
                OperatingSystem.Windows to ("WindowsKeychain" to true),
                OperatingSystem.Wasm to (null to false),
            )
            keysOf(system = null, isNativeAllowed = true, service = STUDIO).keychain shouldBe null
        }
    }
})
