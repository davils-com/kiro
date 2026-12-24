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

package com.davils.kiro.ui.markdown.view.internal

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.davils.kiro.translation.core.message.Message
import com.davils.kiro.ui.components.alert.Alert
import com.davils.kiro.ui.components.alert.AlertDescription
import com.davils.kiro.ui.components.alert.AlertVariant
import com.davils.kiro.ui.core.translation.text
import com.davils.kiro.ui.markdown.parser.MarkdownFailure
import com.davils.kiro.ui.markdown.texts.MarkdownTexts

@Composable
internal fun FailureNote(failure: MarkdownFailure, modifier: Modifier = Modifier) {
    Alert(modifier = modifier, variant = AlertVariant.Destructive) {
        AlertDescription(text = messageOf(failure).text())
    }
}

private fun messageOf(failure: MarkdownFailure): Message = when (failure) {
    MarkdownFailure.TooLong -> MarkdownTexts.failure.tooLong
}
