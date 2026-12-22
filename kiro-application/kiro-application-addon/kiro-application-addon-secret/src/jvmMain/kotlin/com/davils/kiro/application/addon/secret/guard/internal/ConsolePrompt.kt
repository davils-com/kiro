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
import com.davils.kiro.application.core.passphrase.PassphrasePrompt
import com.davils.kiro.application.core.passphrase.PassphrasePurpose
import com.davils.kiro.application.core.passphrase.PassphraseRequest
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.isActive
import java.io.Console

internal class ConsolePrompt(
    private val service: String,
    private val read: (String) -> CharArray?,
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
) : PassphrasePrompt {
    private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + dispatcher)

    override suspend fun ask(request: PassphraseRequest): PassphraseAnswer {
        val asked = scope.async {
            val answer = answerOf(request)
            if (!isActive) (answer as? PassphraseAnswer.Given)?.run { characters.fill(Char(0)) }
            answer
        }
        try {
            return asked.await()
        } finally {
            asked.cancel()
        }
    }

    private fun answerOf(request: PassphraseRequest): PassphraseAnswer {
        val isNew = request.purpose == PassphrasePurpose.Create
        val rule = " with at least ${request.minimumLength} characters".takeIf { isNew }.orEmpty()
        val label = "New passphrase".takeIf { isNew } ?: "Passphrase"
        val first = read("$label for the secrets of $service$rule: ") ?: return PassphraseAnswer.Cancelled
        return PassphraseAnswer.Given(first.takeUnless { isNew } ?: confirmed(first))
    }

    private fun confirmed(first: CharArray): CharArray {
        val second = read("The same again: ")
        val isSame = second.contentEquals(first)
        second?.fill(Char(0))
        if (isSame) return first
        first.fill(Char(0))
        return CharArray(0)
    }

    companion object {
        fun of(service: String, console: Console? = System.console()): ConsolePrompt? {
            val terminal = console?.takeIf(Console::isTerminal) ?: return null
            return ConsolePrompt(service = service, read = { text -> terminal.readPassword("%s", text) })
        }
    }
}
