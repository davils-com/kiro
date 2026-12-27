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

package com.davils.kiro.application.addon.shortcut.capture

import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.unit.dp
import com.davils.kiro.application.addon.shortcut.action.ShortcutAction
import com.davils.kiro.application.addon.shortcut.bench.Bench
import com.davils.kiro.application.addon.shortcut.bench.bench
import com.davils.kiro.application.addon.shortcut.bench.press
import com.davils.kiro.application.addon.shortcut.bench.primary
import com.davils.kiro.application.addon.shortcut.fixture.actionOf
import com.davils.kiro.application.addon.shortcut.fixture.keys
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.shouldBe

private const val RECORDER: String = "recorder"
private const val OTHER: String = "other"
private const val SAVED: String = "saved"
private const val HOLD: Long = 1_000L

private const val SAVE_KEYS: String = "Primary+S"
private val save: ShortcutAction = actionOf("save", SAVE_KEYS)

@OptIn(ExperimentalTestApi::class)
private fun recording(shown: State<Boolean> = mutableStateOf(true), block: Bench.(ShortcutCapture) -> Unit) {
    bench({ log -> handle(save) { log += SAVED } }) {
        val captures = mutableListOf<ShortcutCapture>()
        show {
            val capture = rememberShortcutCapture()
            captures += capture
            val recorder = Modifier
                .testTag(RECORDER)
                .size(10.dp)
                .shortcutCapture(capture)
                .focusable()
            if (shown.value) Box(recorder)
            Box(Modifier.testTag(OTHER).size(10.dp).clickable {})
        }
        onNodeWithTag(RECORDER).requestFocus()
        block(captures.first())
    }
}

class ShortcutCaptureTest : FunSpec({
    test("records the keys with the primary modifier and holds every shortcut meanwhile") {
        recording { capture ->
            runOnIdle { capture.start() }
            primary(Key.S)
            capture.recorded shouldBe keys(SAVE_KEYS)
            primary(Key.K)
            capture.recorded shouldBe keys("Primary+S Primary+K")
            log.shouldBeEmpty()
            runOnIdle { capture.stop() }
            primary(Key.S)
            log shouldBe listOf(SAVED)
            capture.recorded shouldBe keys("Primary+S Primary+K")
        }
    }

    test("begins anew after the longest sequence") {
        recording { capture ->
            runOnIdle { capture.start() }
            listOf(Key.F1, Key.F2, Key.F3, Key.F4).forEach { key -> press(key) }
            capture.recorded shouldBe keys("F4")
            runOnIdle { capture.start() }
            capture.recorded shouldBe null
        }
    }

    test("ends when the focus leaves the element, with a key, with the mouse or because the element is gone") {
        val shown = mutableStateOf(true)
        val leaving = listOf<Bench.() -> Unit>(
            { press(Key.Tab) },
            { onNodeWithTag(OTHER).performClick() },
            { onNodeWithTag(OTHER).requestFocus() },
            { shown.value = false },
        )
        recording(shown) { capture ->
            leaving.forEachIndexed { index, leave ->
                onNodeWithTag(RECORDER).requestFocus()
                runOnIdle { capture.start() }
                keymap.paused.value shouldBe true
                leave()
                waitForIdle()
                capture.isRecording shouldBe false
                keymap.paused.value shouldBe false
                primary(Key.S)
                log.size shouldBe index + 1
            }
        }
    }

    test("holds the shortcuts from when the element has the focus, also when it began before") {
        recording { capture ->
            onNodeWithTag(OTHER).requestFocus()
            runOnIdle { capture.start() }
            keymap.paused.value shouldBe false
            onNodeWithTag(RECORDER).requestFocus()
            waitForIdle()
            keymap.paused.value shouldBe true
            primary(Key.S)
            capture.recorded shouldBe keys(SAVE_KEYS)
            log.shouldBeEmpty()
        }
    }

    test("records a key once, however long it is held") {
        recording { capture ->
            runOnIdle { capture.start() }
            onNodeWithTag(RECORDER).performKeyInput {
                keyDown(Key.F1)
                advanceEventTime(HOLD)
                keyUp(Key.F1)
            }
            waitForIdle()
            capture.recorded shouldBe keys("F1")
        }
    }

    test("ends with Escape and lets the Tab key through") {
        recording { capture ->
            runOnIdle { capture.start() }
            press(Key.Escape)
            capture.isRecording shouldBe false
            capture.recorded shouldBe null
            runOnIdle { capture.start() }
            press(Key.Tab)
            onNodeWithTag(OTHER).assertIsFocused()
            capture.recorded shouldBe null
        }
    }
})
