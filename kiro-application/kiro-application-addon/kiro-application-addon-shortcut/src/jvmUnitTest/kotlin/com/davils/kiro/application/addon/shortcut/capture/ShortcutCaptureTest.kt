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

import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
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

private val save: ShortcutAction = actionOf("save", "Primary+S")

@OptIn(ExperimentalTestApi::class)
private fun recording(block: Bench.(ShortcutCapture) -> Unit) {
    bench({ log -> handle(save) { log += "saved" } }) {
        val captures = mutableListOf<ShortcutCapture>()
        show {
            val capture = rememberShortcutCapture()
            captures += capture
            val recorder = Modifier
                .testTag(RECORDER)
                .size(10.dp)
                .shortcutCapture(capture)
                .focusable()
            Box(recorder)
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
            capture.recorded shouldBe keys("Primary+S")
            primary(Key.K)
            capture.recorded shouldBe keys("Primary+S Primary+K")
            log.shouldBeEmpty()
            runOnIdle { capture.stop() }
            primary(Key.S)
            log shouldBe listOf("saved")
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

    test("ends with Escape and lets the Tab key through") {
        recording { capture ->
            runOnIdle { capture.start() }
            press(Key.Tab)
            capture.recorded shouldBe null
            press(Key.Escape)
            capture.isRecording shouldBe false
            capture.recorded shouldBe null
        }
    }
})
