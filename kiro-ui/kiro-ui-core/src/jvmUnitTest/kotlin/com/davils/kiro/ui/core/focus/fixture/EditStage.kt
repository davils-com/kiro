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

package com.davils.kiro.ui.core.focus.fixture

import androidx.compose.foundation.text.BasicSecureTextField
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.requestFocus
import com.davils.kiro.ui.core.focus.FocusScopeState
import com.davils.kiro.ui.core.focus.TextEdit
import com.davils.kiro.ui.core.focus.focusAnchor
import com.davils.kiro.ui.core.focus.textInput

@OptIn(ExperimentalTestApi::class)
internal class EditStage(private val test: ComposeUiTest) : ComposeUiTest by test {
    val scope: FocusScopeState = FocusScopeState()
    val field: TextFieldState = TextFieldState()
    val secret: TextFieldState = TextFieldState(initialText = "secret")
    val fixed: TextFieldState = TextFieldState(initialText = "fixed")
    var isFieldShown: Boolean by mutableStateOf(true)
    val clipboard: MemoryClipboard = MemoryClipboard()

    val possible: Set<TextEdit> get() = TextEdit.entries.filter(scope::canEdit).toSet()

    fun show() {
        setContent {
            CompositionLocalProvider(LocalClipboard provides clipboard) {
                Scoped(state = scope) {
                    if (isFieldShown) {
                        BasicTextField(state = field, modifier = marked(FIELD, field))
                    }
                    BasicSecureTextField(state = secret, modifier = marked(SECRET, secret))
                    BasicTextField(state = fixed, modifier = marked(FIXED, fixed), readOnly = true)
                    Target(OTHER)
                }
                Target(MENU)
            }
        }
        waitForIdle()
    }

    fun focus(tag: String) {
        onNodeWithTag(tag).requestFocus()
        waitForIdle()
    }

    fun edit(edit: TextEdit): Boolean {
        val isDone = runOnIdle { scope.edit(edit) }
        waitForIdle()
        return isDone
    }

    @Composable
    private fun marked(tag: String, state: TextFieldState): Modifier {
        val tagged = Modifier.testTag(tag)
        return tagged.textInput(state).focusAnchor()
    }

    companion object {
        const val FIELD: String = "field"
        const val SECRET: String = "secret"
        const val FIXED: String = "fixed"
        const val OTHER: String = "other"
        const val MENU: String = "menu"
    }
}
