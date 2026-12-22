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
package com.davils.kiro.application.addon.desktop.internal

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.ApplicationScope
import androidx.compose.ui.window.WindowPosition
import androidx.compose.ui.window.rememberWindowState
import com.davils.kiro.application.addon.desktop.texts.DesktopTexts
import com.davils.kiro.application.addon.navigation.ui.ApplicationDialog
import com.davils.kiro.application.core.passphrase.PassphraseAnswer
import com.davils.kiro.application.core.passphrase.PassphrasePrompt
import com.davils.kiro.application.core.passphrase.PassphrasePurpose
import com.davils.kiro.application.core.passphrase.PassphraseRequest
import com.davils.kiro.ui.core.translation.text
import com.davils.kiro.ui.window.ChromeWindow
import com.davils.kiro.ui.window.rememberChromeWindowState
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

internal class PassphraseDialog(private val patience: Duration = 5.seconds) : PassphrasePrompt, ApplicationDialog {
    private val asking: Mutex = Mutex()
    private val presence: MutableStateFlow<Boolean> = MutableStateFlow(false)
    private val current: MutableStateFlow<PassphraseQuestion?> = MutableStateFlow(null)

    override suspend fun ask(request: PassphraseRequest): PassphraseAnswer = asking.withLock {
        val isShowing = withTimeoutOrNull(patience) { presence.first { found -> found } } ?: false
        if (!isShowing) return PassphraseAnswer.Unavailable
        val question = PassphraseQuestion(request)
        current.value = question
        coroutineScope {
            val leaving = launch {
                val _ = presence.first { found -> !found }
                question.answer(PassphraseAnswer.Cancelled)
            }
            try {
                question.await()
            } finally {
                leaving.cancel()
                current.value = null
            }
        }
    }

    @Composable
    override fun ApplicationScope.Content() {
        DisposableEffect(Unit) {
            presence.value = true
            onDispose { presence.value = false }
        }
        val question by current.collectAsState()
        question?.let { found -> key(found) { Window(found) } }
    }

    override fun toString(): String = "PassphraseDialog"

    @Composable
    private fun Window(question: PassphraseQuestion) {
        val isNew = question.request.purpose == PassphrasePurpose.Create
        val title = DesktopTexts.passphrase.create.takeIf { isNew } ?: DesktopTexts.passphrase.unlock
        val size = DpSize(width = 480.dp, height = 460.dp.takeIf { isNew } ?: 340.dp)
        val window = rememberWindowState(position = WindowPosition(Alignment.Center), size = size)
        ChromeWindow(
            onCloseRequest = { question.answer(PassphraseAnswer.Cancelled) },
            title = title.text(),
            state = rememberChromeWindowState(window),
        ) { PassphraseForm(question) }
    }
}
