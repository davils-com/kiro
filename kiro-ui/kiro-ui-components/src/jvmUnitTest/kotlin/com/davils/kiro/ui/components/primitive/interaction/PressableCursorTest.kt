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

package com.davils.kiro.ui.components.primitive.interaction

import androidx.compose.ui.Modifier
import com.davils.kiro.ui.core.state.pressableCursor
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

class PressableCursorTest : FunSpec({
    context("cursor") {
        test("shows the hand over enabled controls") {
            Modifier.pressableCursor() shouldNotBe Modifier
        }

        test("keeps the arrow over disabled controls") {
            Modifier.pressableCursor(enabled = false) shouldBe Modifier
        }
    }
})
