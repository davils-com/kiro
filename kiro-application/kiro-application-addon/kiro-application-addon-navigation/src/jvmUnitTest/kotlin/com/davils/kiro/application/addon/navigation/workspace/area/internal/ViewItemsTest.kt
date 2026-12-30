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

package com.davils.kiro.application.addon.navigation.workspace.area.internal

import androidx.compose.ui.test.ExperimentalTestApi
import com.davils.kiro.application.addon.navigation.bench.Themed
import com.davils.kiro.application.addon.navigation.bench.benchUiTest
import com.davils.kiro.application.addon.navigation.workspace.WorkspaceState
import com.davils.kiro.application.addon.navigation.workspace.fixture.studio
import com.davils.kiro.application.addon.navigation.workspace.fixture.studioKind
import com.davils.kiro.ui.components.docking.DockItem
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe

private const val GONE: String = "#9"

@OptIn(ExperimentalTestApi::class)
class ViewItemsTest : FunSpec({
    context("the item of a view") {
        test("is an empty one while the layout still names a view that is gone") {
            val kind = studioKind()
            val items = mutableListOf<DockItem>()
            benchUiTest(navigation = studio(kind), kind = kind) { bench ->
                val found = ViewItems(
                    workspace = checkNotNull(bench.window.workspace),
                    state = WorkspaceState.EMPTY,
                    icon = { _ -> null },
                    badge = { _ -> GONE },
                    isFocusMoved = false,
                    hasActions = true,
                    placeholder = {},
                )
                setContent { Themed { items += found.itemOf(GONE) } }
                waitForIdle()
            }
            items.last().title shouldBe GONE
            items.last().badge.shouldBeNull()
        }
    }
})
