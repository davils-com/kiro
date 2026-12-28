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

package com.davils.kiro.application.addon.navigation.ui.fixture

import com.davils.kaddon.core.addon.Addon
import com.davils.kaddon.core.addon.Unconfigured
import com.davils.kaddon.core.addon.UnconfiguredBuilder
import com.davils.kaddon.core.addon.createAddon
import com.davils.kiro.application.addon.navigation.Appearances
import com.davils.kiro.application.addon.navigation.appearance.AppearanceState
import com.davils.kiro.application.addon.navigation.ui.ApplicationPart
import com.davils.kiro.application.addon.navigation.ui.ApplicationParts
import com.davils.kiro.application.addon.navigation.ui.StartScreen
import com.davils.kiro.application.addon.navigation.ui.StartScreens
import kotlinx.coroutines.CompletableDeferred

internal const val SPLASH: String = "Starting the studio"

internal const val BROKEN: String = "It did not start"

internal const val GATE_ID: String = "com.acme.gate"

internal const val PART_ID: String = "com.acme.part"

internal fun splashAddon(
    screen: StartScreen,
    id: String = "com.acme.splash",
): Addon<UnconfiguredBuilder, Unconfigured, StartScreen> = createAddon(id = id) {
    extend(StartScreens, screen)
    start { screen }
}

internal fun partAddon(part: ApplicationPart): Addon<UnconfiguredBuilder, Unconfigured, ApplicationPart> =
    createAddon(id = PART_ID) {
        extend(ApplicationParts, part)
        start { part }
    }

internal fun gateAddon(gate: CompletableDeferred<Unit>): Addon<UnconfiguredBuilder, Unconfigured, Unit> =
    createAddon(id = GATE_ID) { start { gate.await() } }

internal fun handoffAddon(): Addon<UnconfiguredBuilder, Unconfigured, Unit> =
    createAddon(id = "com.acme.handoff") { start { conclude("handoff") } }

internal fun appearanceAddon(state: AppearanceState): Addon<UnconfiguredBuilder, Unconfigured, AppearanceState> =
    createAddon(id = "com.acme.appearance") {
        extend(Appearances, state)
        start { state }
    }
