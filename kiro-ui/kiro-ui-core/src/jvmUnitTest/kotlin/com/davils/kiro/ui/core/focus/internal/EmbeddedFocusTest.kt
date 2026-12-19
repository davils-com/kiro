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

package com.davils.kiro.ui.core.focus.internal

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import javax.swing.JPanel
import javax.swing.JRootPane
import javax.swing.JTextField

class EmbeddedFocusTest : FunSpec({
    test("a component of Swing next to the content keeps the focus, the frame around it does not count") {
        val field = JTextField()
        JPanel().add(field)
        isEmbedded(field) shouldBe true
        isEmbedded(JRootPane()) shouldBe false
    }

    test("nothing is embedded while nothing has the focus") {
        isFocusEmbedded() shouldBe false
    }
})
