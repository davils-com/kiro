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

package com.davils.kiro.ui.web.surface.internal

import com.davils.kiro.ui.web.WebEnvironment
import io.kotest.core.spec.style.FunSpec
import io.kotest.extensions.system.withSystemProperty
import io.kotest.matchers.shouldBe

private const val KEY: String = "compose.interop.blending"

class BlendingTest : FunSpec({
    test("an application can draw over pages once it prepared for it") {
        withSystemProperty(key = KEY, value = null) {
            canDrawOver(null) shouldBe false
            WebEnvironment.prepare()
            canDrawOver(null) shouldBe true
        }
    }

    test("an application that decided itself keeps its decision") {
        withSystemProperty(key = KEY, value = "false") {
            WebEnvironment.prepare()
            canDrawOver(null) shouldBe false
        }
    }
})
