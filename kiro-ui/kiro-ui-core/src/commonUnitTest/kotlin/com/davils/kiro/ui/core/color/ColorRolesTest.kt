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

package com.davils.kiro.ui.core.color

import androidx.compose.ui.graphics.Color
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeSameInstanceAs

private const val SCRIM_ALPHA: Float = 0.25f

class ColorRolesTest : FunSpec({
    context("the roles of the colors") {
        test("are complete and in their order") {
            val roles = Colors.light().roles()
            roles.keys.toList() shouldContainExactly ColorRole.entries
        }

        test("are found by their names") {
            ColorRole.entries.map { role -> ColorRole.of(role.path) } shouldContainExactly ColorRole.entries
            ColorRole.of("surface").shouldBeNull()
        }
    }

    context("replacing roles") {
        test("changes each role and no other") {
            val colors = Colors.dark()
            val known = colors.roles()
            ColorRole.entries.forEach { role ->
                colors.with(mapOf(role to Color.Cyan)).roles() shouldBe known + (role to Color.Cyan)
            }
        }

        test("keeps the same colors without a role") {
            val colors = Colors.light()
            colors.with(emptyMap()) shouldBeSameInstanceAs colors
        }

        test("keeps what is no role") {
            val colors = Colors.light().copy(scrimAlpha = SCRIM_ALPHA)
            colors.with(mapOf(ColorRole.Scrim to Color.Red)).scrimAlpha shouldBe SCRIM_ALPHA
        }
    }
})
