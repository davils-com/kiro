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
package com.davils.kiro.application.testing

import com.davils.kiro.application.core.passphrase.PassphraseAnswer
import com.davils.kiro.application.core.passphrase.PassphrasePrompt
import com.davils.kiro.application.core.passphrase.PassphraseRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.getAndUpdate
import kotlinx.coroutines.flow.update

/**
 * A prompt for tests that answers with the passphrases it was given, one after the other, and then as if the user had
 * cancelled. An addon of the test hands it to `ApplicationPassphrases`.
 *
 * Thread-safe.
 *
 * @param answers the passphrases.
 * @constructor Answers with [answers].
 * @since 1.0.0
 */
public class PassphrasePromptMock(vararg answers: String) : PassphrasePrompt {
    private val left: MutableStateFlow<List<String>> = MutableStateFlow(answers.toList())

    private val asked: MutableStateFlow<List<PassphraseRequest>> = MutableStateFlow(emptyList())

    /**
     * What was asked so far.
     *
     * @since 1.0.0
     */
    public val requests: List<PassphraseRequest> get() = asked.value

    override suspend fun ask(request: PassphraseRequest): PassphraseAnswer {
        asked.update { found -> found + request }
        val answers = left.getAndUpdate { found -> found.drop(1) }
        val answer = answers.firstOrNull() ?: return PassphraseAnswer.Cancelled
        return PassphraseAnswer.Given(answer.toCharArray())
    }

    /**
     * Shows how many answers are left.
     *
     * @return the prompt as text.
     * @since 1.0.0
     */
    override fun toString(): String = "PassphrasePromptMock(left=${left.value.size})"
}
