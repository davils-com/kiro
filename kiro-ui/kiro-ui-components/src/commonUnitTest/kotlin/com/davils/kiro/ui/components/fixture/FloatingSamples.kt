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

package com.davils.kiro.ui.components.fixture

import androidx.compose.ui.graphics.Color
import com.davils.kiro.ui.components.floatingpanel.FloatingPanelStyles
import com.davils.kiro.ui.components.hint.HintStyles
import com.davils.kiro.ui.components.primitive.overlay.Side
import com.davils.kiro.ui.components.toggletooltip.ToggleTooltipStyles
import com.davils.kiro.ui.components.tour.TourStep
import com.davils.kiro.ui.components.tour.TourStyles
import com.davils.kiro.ui.core.Theme

internal fun floatingSamples(): List<ValueSample> {
    val theme = Theme.light()
    val panel = FloatingPanelStyles.Default.resolve(theme)
    val hint = HintStyles.Default.resolve(theme)
    val toggle = ToggleTooltipStyles.Default.resolve(theme)
    val step = TourStep(key = "search", title = "Search", description = "Find a message.")
    val tour = TourStyles.Default.resolve(theme)
    return listOf(
        ValueSample(
            name = "FloatingPanelStyle",
            value = panel,
            copy = panel.copy(),
            changed = panel.copy(headerContainer = Color.Red),
        ),
        ValueSample(
            name = "HintStyle",
            value = hint,
            copy = hint.copy(),
            changed = hint.copy(keys = hint.keys.copy(container = Color.Red)),
        ),
        ValueSample(
            name = "ToggleTooltipStyle",
            value = toggle,
            copy = toggle.copy(),
            changed = toggle.copy(label = "Details"),
        ),
        ValueSample(
            name = "TourStep",
            value = step,
            copy = step.copy(),
            changed = step.copy(side = Side.Top),
        ),
        ValueSample(
            name = "TourStyle",
            value = tour,
            copy = tour.copy(),
            changed = tour.copy(scrim = Color.Red),
        ),
    )
}
