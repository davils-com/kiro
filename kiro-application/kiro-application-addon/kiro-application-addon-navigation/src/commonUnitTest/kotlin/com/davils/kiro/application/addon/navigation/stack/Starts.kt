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

package com.davils.kiro.application.addon.navigation.stack

import com.davils.kiro.application.addon.navigation.fixture.Door
import com.davils.kiro.application.addon.navigation.fixture.Editor
import com.davils.kiro.application.addon.navigation.fixture.Gate
import com.davils.kiro.application.addon.navigation.fixture.OverviewRoute
import com.davils.kiro.application.addon.navigation.fixture.TabsRoute
import com.davils.kiro.application.addon.navigation.fixture.screen
import com.davils.kiro.application.addon.navigation.route.Destination
import com.davils.kiro.application.core.controller.NoController
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

internal class Starts(val gate: Gate = Gate()) {
    val created: MutableStateFlow<Int> = MutableStateFlow(0)

    val overview: Destination<OverviewRoute, Editor> = screen(id = "overview", sample = OverviewRoute) {
        guard(gate)
        controller { _ ->
            created.update { count -> count + 1 }
            Editor(Door())
        }
    }

    val tabs: Destination<TabsRoute, NoController> = screen(id = "tabs", sample = TabsRoute) {
        sections { section(overview, OverviewRoute) }
    }
}
