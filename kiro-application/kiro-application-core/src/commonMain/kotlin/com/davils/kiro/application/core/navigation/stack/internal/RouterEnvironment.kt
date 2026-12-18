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

package com.davils.kiro.application.core.navigation.stack.internal

import com.davils.kiro.application.core.navigation.Timeouts
import com.davils.kiro.application.core.navigation.guard.internal.PendingConfirmation
import com.davils.kore.core.principal.Principal
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

internal class RouterEnvironment(
    val scope: CoroutineScope,
    val destinations: DestinationLookup,
    val timeouts: Timeouts = Timeouts.DEFAULT,
    val observer: NavigationObserver = NavigationObserver.NONE,
    val pipeline: NavigationPipeline = NavigationPipeline.DIRECT,
    val confirmation: PendingConfirmation = PendingConfirmation(),
    val principal: StateFlow<Principal?> = MutableStateFlow(null),
    val fallback: Target? = null,
) {
    fun within(child: CoroutineScope): RouterEnvironment = RouterEnvironment(
        scope = child,
        destinations = destinations,
        timeouts = timeouts,
        observer = observer,
        pipeline = pipeline,
        confirmation = confirmation,
        principal = principal,
        fallback = fallback,
    )
}
