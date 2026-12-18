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

package com.davils.kiro.application.addon.navigation.input.internal

import androidx.compose.ui.input.key.Key
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class KeyNamesTest : FunSpec({
    context("the name of a key") {
        test("resolves letters, digits, function keys and named keys") {
            keyOf("A") shouldBe Key.A
            keyOf("Z") shouldBe Key.Z
            keyOf("0") shouldBe Key.Zero
            keyOf("9") shouldBe Key.Nine
            keyOf("F1") shouldBe Key.F1
            keyOf("F12") shouldBe Key.F12
            keyOf("Space") shouldBe Key.Spacebar
            keyOf("Left") shouldBe Key.DirectionLeft
            keyOf("Plus") shouldBe Key.Plus
        }

        test("resolves nothing it does not know") {
            keyOf("F25") shouldBe null
            keyOf("a") shouldBe null
        }
    }
})
