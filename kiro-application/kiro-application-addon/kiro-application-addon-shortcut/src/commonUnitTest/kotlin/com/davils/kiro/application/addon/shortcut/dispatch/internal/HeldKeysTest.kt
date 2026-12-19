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

package com.davils.kiro.application.addon.shortcut.dispatch.internal

import androidx.compose.ui.input.key.Key
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds
import kotlin.time.TestTimeSource

class HeldKeysTest : FunSpec({
    test("a key is held until it is released") {
        val held = HeldKeys(TestTimeSource())
        held.press(Key.S) shouldBe false
        held.press(Key.S) shouldBe true
        held.press(Key.A) shouldBe false
        held.release(Key.S)
        held.press(Key.S) shouldBe false
        "$held" shouldBe "HeldKeys(2)"
        held.clear()
        held.press(Key.A) shouldBe false
    }

    test("a release that never arrived does not block the key for long") {
        val time = TestTimeSource()
        val held = HeldKeys(time)
        held.press(Key.S) shouldBe false
        time += 500.milliseconds
        held.press(Key.S) shouldBe true
        time += 2.seconds
        held.press(Key.S) shouldBe false
    }
})
