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

package com.davils.kiro.application.addon.navigation.fixture

import com.davils.kiro.application.addon.navigation.Timeouts
import com.davils.kiro.application.addon.navigation.guard.internal.RedirectCondition
import com.davils.kiro.application.addon.navigation.route.Destination
import com.davils.kiro.application.addon.navigation.window.WindowKind
import com.davils.kiro.application.addon.navigation.window.WindowPlatform
import com.davils.kiro.application.addon.navigation.window.internal.KindLookup
import com.davils.kiro.application.addon.navigation.window.internal.WindowPipeline
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

internal class DeskOptions(
    val platform: WindowPlatform = WindowPlatform.MULTIPLE,
    val pipeline: WindowPipeline = WindowPipeline.DIRECT,
    val main: WindowKind<*>? = null,
    val kinds: KindLookup = KindLookup { _ -> true },
    val access: Access = Access(),
    val timeouts: Timeouts = Timeouts.DEFAULT,
    val conditions: List<RedirectCondition> = emptyList(),
    val gone: StateFlow<Set<Destination<*, *>>> = MutableStateFlow(emptySet()),
)
