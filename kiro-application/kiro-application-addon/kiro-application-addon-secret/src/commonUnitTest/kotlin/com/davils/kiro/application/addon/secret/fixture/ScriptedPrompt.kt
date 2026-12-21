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
package com.davils.kiro.application.addon.secret.fixture

import com.davils.kiro.application.core.passphrase.PassphraseAnswer
import com.davils.kiro.application.core.passphrase.PassphrasePrompt
import com.davils.kiro.application.core.passphrase.PassphraseRequest
import kotlinx.coroutines.awaitCancellation

internal class ScriptedPrompt(vararg answers: String?, private val isWaiting: Boolean = false) : PassphrasePrompt {
    private val left: MutableList<String?> = answers.toMutableList()

    val requests: MutableList<PassphraseRequest> = mutableListOf()

    fun add(answer: String?) {
        left += answer
    }

    override suspend fun ask(request: PassphraseRequest): PassphraseAnswer {
        requests += request
        if (isWaiting) awaitCancellation()
        val answer = left.removeFirstOrNull() ?: return PassphraseAnswer.Cancelled
        return PassphraseAnswer.Given(answer.toCharArray())
    }
}
