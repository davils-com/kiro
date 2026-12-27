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

package com.davils.kiro.application.addon.navigation.stack.internal

import com.davils.kiro.application.addon.navigation.guard.internal.PendingConfirmation
import com.davils.kiro.application.addon.navigation.stack.StackOverflow
import com.davils.kiro.application.addon.navigation.window.WindowHandle
import com.davils.kore.core.principal.Principal
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

internal class RouterEnvironment(
    val scope: CoroutineScope,
    val destinations: DestinationLookup,
    val timing: Timing = Timing(),
    val observer: NavigationObserver = NavigationObserver.NONE,
    val pipeline: NavigationPipeline = NavigationPipeline.DIRECT,
    val principal: StateFlow<Principal?> = MutableStateFlow(null),
    val homes: Homes = Homes(),
    val overflow: StackOverflow = StackOverflow.Refuse,
    private val place: RouterPlace = RouterPlace(holding = Holding(destinations)),
) {
    val confirmation: PendingConfirmation get() = place.confirmation

    val window: WindowHandle? get() = place.window

    val holding: Holding get() = place.holding

    fun within(child: CoroutineScope): RouterEnvironment = copy(scope = child)

    fun copy(
        scope: CoroutineScope = this.scope,
        destinations: DestinationLookup = this.destinations,
        observer: NavigationObserver = this.observer,
        confirmation: PendingConfirmation = this.confirmation,
        window: WindowHandle? = this.window,
        homes: Homes = this.homes,
        holding: Holding = this.holding,
    ): RouterEnvironment = RouterEnvironment(
        scope = scope,
        destinations = destinations,
        timing = timing,
        observer = observer,
        pipeline = pipeline,
        principal = principal,
        homes = homes,
        overflow = overflow,
        place = RouterPlace(window = window, confirmation = confirmation, holding = holding),
    )
}
