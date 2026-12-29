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

import com.davils.kiro.application.addon.navigation.route.Destination
import com.davils.kiro.application.addon.navigation.stack.internal.DestinationIndex
import com.davils.kiro.application.addon.navigation.stack.internal.Homes
import com.davils.kiro.application.addon.navigation.stack.internal.RouterEnvironment
import com.davils.kiro.application.addon.navigation.stack.internal.Target
import com.davils.kiro.application.addon.navigation.stack.internal.Timing
import com.davils.kiro.application.addon.navigation.window.WindowHandle
import com.davils.kiro.application.addon.navigation.window.WindowKind
import com.davils.kiro.application.addon.navigation.window.WindowKindBuilder
import com.davils.kiro.application.addon.navigation.window.internal.WindowEnvironment
import com.davils.kiro.application.addon.navigation.window.internal.WindowHandleImpl
import com.davils.kiro.application.addon.navigation.window.internal.WindowRouterImpl
import com.davils.kiro.application.addon.navigation.window.windowKind
import com.davils.kiro.application.core.controller.NoController
import com.davils.kore.core.principal.principal
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

internal class Desk(
    val scope: CoroutineScope,
    val router: WindowRouterImpl,
    val journal: Journal,
    val log: WindowLog,
    val exits: MutableStateFlow<Int>,
    val closings: MutableStateFlow<Int>,
    val destinations: List<Destination<*, *>>,
    val fallback: Target?,
) {
    val windows: List<WindowHandle> get() = router.windows.value

    val window: WindowHandleImpl get() = router.handles.single()

    fun handleOf(window: WindowHandle): WindowHandleImpl = router.handles.single { found -> found === window }
}

internal suspend fun desk(
    vararg destinations: Destination<*, *>,
    options: DeskOptions = DeskOptions(),
    block: suspend Desk.() -> Unit,
) {
    val scope = CoroutineScope(currentCoroutineContext().minusKey(Job) + SupervisorJob())
    try {
        val journal = Journal()
        val log = WindowLog()
        val exits = MutableStateFlow(0)
        val closings = MutableStateFlow(0)
        val known = listOf(Home, ServerPage) + destinations
        val pages = RouterEnvironment(
            scope = scope,
            destinations = Directory(index = DestinationIndex(known), gone = options.gone),
            timing = Timing(timeouts = options.timeouts),
            observer = journal,
            principal = options.access.principal,
            homes = Homes(fallback = options.access.fallback),
        )
        val environment = WindowEnvironment(
            pages = pages,
            kinds = options.kinds,
            main = options.main,
            platform = options.platform,
            pipeline = options.pipeline,
            observer = log,
            exit = { exits.update { count -> count + 1 } },
            closingLast = { closings.update { count -> count + 1 } },
            conditions = options.conditions,
        )
        val desk = Desk(
            scope = scope,
            router = WindowRouterImpl(environment),
            journal = journal,
            log = log,
            exits = exits,
            closings = closings,
            destinations = known,
            fallback = options.access.fallback,
        )
        desk.block()
    } finally {
        scope.cancel()
    }
}

internal fun kindOf(
    id: String = "main",
    block: WindowKindBuilder<NoController>.() -> Unit = {},
): WindowKind<NoController> = windowKind(id = id) {
    start(Home)
    block()
}
