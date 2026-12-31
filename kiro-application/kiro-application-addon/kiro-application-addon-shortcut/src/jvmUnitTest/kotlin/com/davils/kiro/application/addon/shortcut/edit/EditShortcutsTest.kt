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

package com.davils.kiro.application.addon.shortcut.edit

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.requestFocus
import com.davils.kiro.application.addon.shortcut.action.ShortcutAction
import com.davils.kiro.application.addon.shortcut.bench.Bench
import com.davils.kiro.application.addon.shortcut.bench.bench
import com.davils.kiro.application.addon.shortcut.dispatch.ShortcutRunner
import com.davils.kiro.application.addon.shortcut.dispatch.rememberShortcutRunner
import com.davils.kiro.application.addon.shortcut.fixture.actionOf
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.input.Input
import com.davils.kiro.ui.components.text.Text
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe

private const val FIELD: String = "field"
private const val OTHER: String = "other"
private const val TEXT: String = "words"

private val ACTIONS: List<ShortcutAction> = listOf(
    EditActions.Undo,
    EditActions.Redo,
    EditActions.Cut,
    EditActions.Copy,
    EditActions.Paste,
    EditActions.SelectAll,
)

@OptIn(ExperimentalTestApi::class)
private fun Bench.editing(): ShortcutRunner {
    var runner: ShortcutRunner? = null
    var text by mutableStateOf("")
    show {
        EditShortcuts()
        runner = rememberShortcutRunner(isFollowing = true)
        Input(value = text, onValueChange = { typed -> text = typed }, modifier = Modifier.testTag(FIELD))
        Button(onClick = {}, modifier = Modifier.testTag(OTHER)) { Text(OTHER) }
    }
    return runner.shouldNotBeNull()
}

@OptIn(ExperimentalTestApi::class)
class EditShortcutsTest : FunSpec({
    context("the actions that edit a text") {
        test("have an id, a title and keys of their own") {
            ACTIONS.map { action -> action.id } shouldContainExactly
                listOf("edit.undo", "edit.redo", "edit.cut", "edit.copy", "edit.paste", "edit.select-all")
            ACTIONS.map { action -> action.title }.toSet().size shouldBe ACTIONS.size
            ACTIONS.filterNot { action -> action in EditActions }.shouldBeEmpty()
            (actionOf("print") in EditActions) shouldBe false
        }

        test("act on the field that has the focus") {
            bench {
                val runner = editing()
                ACTIONS.filter(runner::canRun).shouldBeEmpty()
                onNodeWithTag(FIELD).requestFocus()
                onNodeWithTag(FIELD).performTextInput(TEXT)
                waitForIdle()
                runner.run(EditActions.SelectAll) shouldBe true
                waitForIdle()
                runner.run(EditActions.Cut) shouldBe true
                waitForIdle()
                onNodeWithTag(FIELD).assertTextEquals("")
                runner.run(EditActions.Undo) shouldBe true
                waitForIdle()
                onNodeWithTag(FIELD).assertTextEquals(TEXT)
                runner.run(EditActions.Redo) shouldBe true
                waitForIdle()
                onNodeWithTag(FIELD).assertTextEquals("")
            }
        }

        test("rest while something else has the focus") {
            bench {
                val runner = editing()
                onNodeWithTag(FIELD).requestFocus()
                onNodeWithTag(FIELD).performTextInput(TEXT)
                waitForIdle()
                runner.canRun(EditActions.SelectAll) shouldBe true
                onNodeWithTag(OTHER).requestFocus()
                waitForIdle()
                ACTIONS.map(runner::run) shouldBe List(size = ACTIONS.size) { false }
            }
        }
    }
})
