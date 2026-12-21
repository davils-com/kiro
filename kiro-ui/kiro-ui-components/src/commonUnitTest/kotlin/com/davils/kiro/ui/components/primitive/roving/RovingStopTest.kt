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

package com.davils.kiro.ui.components.primitive.roving

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class RovingStopTest : FunSpec({
    test("stops at the preferred item while it can take the focus") {
        rovingStop(preferred = 1, isEnabled = listOf(true, true, true)) shouldBe 1
    }

    test("stops at the first item that can take the focus otherwise") {
        rovingStop(preferred = 1, isEnabled = listOf(false, false, true)) shouldBe 2
        rovingStop(preferred = -1, isEnabled = listOf(true, true)) shouldBe 0
        rovingStop(preferred = 9, isEnabled = listOf(false, true)) shouldBe 1
    }

    test("stops nowhere when nothing can take the focus") {
        rovingStop(preferred = 0, isEnabled = listOf(false, false)) shouldBe -1
        rovingStop(preferred = 0, isEnabled = emptyList()) shouldBe -1
    }
})
