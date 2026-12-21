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

package com.davils.kiro.ui.components.pagination

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.davils.kiro.ui.components.fixture.Themed
import com.davils.kiro.ui.components.fixture.runLoggingComposeUiTest
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.ControlDensity
import com.davils.kiro.ui.core.spacing.ControlSizes
import com.davils.kiro.ui.core.spacing.invoke
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

@OptIn(ExperimentalTestApi::class)
class PaginationTest : FunSpec({
    context("styles") {
        test("space links by half a step and tighten the edge links to a step and a half") {
            val light = Theme.light()
            val style = PaginationStyles.Default.resolve(light)

            style.gap shouldBe light.spacing(steps = 0.5f)
            style.edgePadding shouldBe light.spacing(steps = 1.5f)
            style.ellipsisBox shouldBe light.sizes.md.height
            style.iconSize shouldBe light.sizes.md.icon
        }

        test("follow the density of the theme") {
            val light = Theme.light()
            val compact = light.copy(sizes = ControlSizes.from(density = ControlDensity.Compact))

            PaginationStyles.Default.resolve(compact).ellipsisBox shouldBe compact.sizes.md.height
        }
    }

    context("pagination") {
        test("moves between pages") {
            val moves = runLoggingComposeUiTest<(Int) -> Int> { log ->
                setContent {
                    Themed {
                        Pagination {
                            PaginationPrevious(onClick = { log { page -> page - 1 } })
                            PaginationLink(onClick = { log { 1 } }) { Text("1") }
                            PaginationLink(onClick = {}, isActive = true) { Text("2") }
                            PaginationEllipsis(contentDescription = "More pages")
                            PaginationNext(onClick = { log { page -> page + 1 } })
                        }
                    }
                }

                onNodeWithText("2").assertIsSelected()
                onNodeWithText("Next").performClick()
                onNodeWithText("Previous").performClick()
                onNodeWithText("Previous").performClick()
                onNodeWithContentDescription("More pages").assertExists()
            }

            moves.fold(initial = 2) { page, move -> move(page) } shouldBe 1
        }
    }
})
