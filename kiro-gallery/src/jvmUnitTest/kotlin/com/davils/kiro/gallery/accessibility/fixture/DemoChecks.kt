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

package com.davils.kiro.gallery.accessibility.fixture

import com.davils.kiro.gallery.demo.demos
import com.davils.kiro.ui.core.Theme
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

internal fun FunSpec.checkDemos(theme: Theme, textScale: Float = 1f, leftOut: Set<String> = emptySet()) {
    val audit = DemoAudit(theme = theme, textScale = textScale)
    val sections = demos.flatMap { demo -> demo.sections }
    sections.filter { section -> section.name !in leftOut }.forEach { section ->
        test("${section.name} can be read and used") { audit.findingsOf(section) shouldBe emptyList() }
    }
}
