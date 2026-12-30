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
package com.davils.kiro.ui.components.docking.menu

import com.davils.kiro.ui.components.menu.MenuEntry
import com.davils.kiro.ui.components.menu.MenuScopeImpl
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.shouldBe

private fun entry(label: String): ViewMenuEntry = ViewMenuEntry(label = label, onClick = {})

private fun linesOf(vararg sections: List<ViewMenuEntry>): List<Boolean> {
    val scope = MenuScopeImpl()
    scope.sections(sections.toList())
    return scope.entries.map { found -> found == MenuEntry.Separator }
}

class SectionsTest : FunSpec({
    test("a line stands between two sections and nowhere else") {
        linesOf(listOf(entry("a"), entry("b")), listOf(entry("c"))) shouldBe listOf(false, false, true, false)
    }

    test("a section without an entry leaves no line behind, wherever it stands") {
        linesOf(emptyList(), listOf(entry("a")), emptyList(), listOf(entry("b")), emptyList()) shouldBe
            listOf(false, true, false)
        linesOf(emptyList(), emptyList()).shouldBeEmpty()
    }
})
