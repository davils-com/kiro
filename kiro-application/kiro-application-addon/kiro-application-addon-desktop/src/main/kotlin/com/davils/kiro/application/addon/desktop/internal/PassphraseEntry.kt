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

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.davils.kiro.application.core.passphrase.PassphraseAnswer
import com.davils.kiro.application.core.passphrase.PassphrasePurpose

@Stable
internal class PassphraseEntry(private val question: PassphraseQuestion) {
    private val minimumLength: Int = question.request.minimumLength
    private var isTouched: Boolean by mutableStateOf(false)

    val isNew: Boolean = question.request.purpose == PassphrasePurpose.Create

    var text: String by mutableStateOf("")

    var repeated: String by mutableStateOf("")

    val isWrong: Boolean get() = !isNew && question.request.attempt > 1 && text.isEmpty()

    val isDifferent: Boolean get() = isTouched && repeated != text

    private val isReady: Boolean
        get() {
            val isConfirmed = text.length >= minimumLength && text == repeated
            return text.isNotEmpty() && (!isNew || isConfirmed)
        }

    fun submit() {
        isTouched = true
        if (isReady) question.answer(PassphraseAnswer.Given(text.toCharArray()))
    }

    fun cancel() {
        question.answer(PassphraseAnswer.Cancelled)
    }
}
