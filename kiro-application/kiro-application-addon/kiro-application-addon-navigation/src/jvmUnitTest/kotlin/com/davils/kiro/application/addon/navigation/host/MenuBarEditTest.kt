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

package com.davils.kiro.application.addon.navigation.host

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.requestFocus
import com.davils.kiro.application.addon.navigation.NavigationBuilder
import com.davils.kiro.application.addon.navigation.bench.Home
import com.davils.kiro.application.addon.navigation.bench.WAIT
import com.davils.kiro.application.addon.navigation.bench.benchUiTest
import com.davils.kiro.application.addon.navigation.bench.waitFor
import com.davils.kiro.application.addon.navigation.shell.Shell
import com.davils.kiro.application.addon.shortcut.edit.EditActions
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.input.Input
import com.davils.kiro.ui.components.text.Text
import io.kotest.core.spec.style.FunSpec
import java.util.concurrent.CopyOnWriteArrayList

private const val EDIT: String = "Edit"
private const val FIELD: String = "field"
private const val TEXT: String = "words"
private const val UNDO: String = "Undo"
private const val CUT: String = "Cut"

private val navigation: NavigationBuilder.() -> Unit = {
    windows(BarWindow)
    destinations(Home)
    menu(Bar) {
        group(label = EDIT) {
            command(EditActions.Undo)
            command(EditActions.Cut)
            command(EditActions.SelectAll)
        }
    }
}

private fun typing(): Shell {
    var text by mutableStateOf("")
    return Shell {
        Column {
            Input(value = text, onValueChange = { typed -> text = typed }, modifier = Modifier.testTag(FIELD))
            Button(onClick = {}, modifier = Modifier.testTag(STAGE_PAGE)) { Text(STAGE_PAGE) }
        }
    }
}

@OptIn(ExperimentalTestApi::class)
private fun BarStage.open() {
    onNodeWithText(EDIT).performClick()
    waitFor(UNDO)
}

@OptIn(ExperimentalTestApi::class)
class MenuBarEditTest : FunSpec({
    context("the menu Edit of a drawn menu bar") {
        test("changes the field the user came from, and is disabled for any other element") {
            benchUiTest(navigation = navigation, kind = BarWindow) { bench ->
                val log = CopyOnWriteArrayList<String>()
                with(BarStage(test = this, bench = bench, log = log, shell = typing())) {
                    show()
                    open()
                    listOf(UNDO, CUT).forEach { label -> onNodeWithText(label).assertIsNotEnabled() }
                    onNodeWithText(EDIT).performClick()
                    onNodeWithTag(FIELD).requestFocus()
                    onNodeWithTag(FIELD).performTextInput(TEXT)
                    waitForIdle()
                    open()
                    onNodeWithText(CUT).assertIsNotEnabled()
                    onNodeWithText("Select all").performClick()
                    onNodeWithTag(FIELD).assertIsFocused()
                    open()
                    onNodeWithText(CUT).assertIsEnabled()
                    onNodeWithText(UNDO).performClick()
                    waitUntil(timeoutMillis = WAIT) {
                        runCatching { onNodeWithTag(FIELD).assertTextContains("") }.isSuccess
                    }
                    onNodeWithTag(FIELD).assertIsFocused()
                }
            }
        }
    }
})
