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

package com.davils.kiro.application.addon.navigation.window.internal

import com.davils.kiro.application.addon.navigation.guard.LeaveReason
import com.davils.kiro.application.addon.navigation.guard.NavigationKind
import com.davils.kiro.application.addon.navigation.guard.internal.PendingConfirmation
import com.davils.kiro.application.addon.navigation.guard.internal.RedirectCondition
import com.davils.kiro.application.addon.navigation.stack.BackStack
import com.davils.kiro.application.addon.navigation.stack.NavigationResult
import com.davils.kiro.application.addon.navigation.stack.NavigationStage
import com.davils.kiro.application.addon.navigation.stack.PageRouter
import com.davils.kiro.application.addon.navigation.stack.internal.ConditionWatcher
import com.davils.kiro.application.addon.navigation.stack.internal.DestinationLookup
import com.davils.kiro.application.addon.navigation.stack.internal.ForeignCall
import com.davils.kiro.application.addon.navigation.stack.internal.Holding
import com.davils.kiro.application.addon.navigation.stack.internal.PageRouterImpl
import com.davils.kiro.application.addon.navigation.stack.internal.RouterEnvironment
import com.davils.kiro.application.addon.navigation.stack.internal.Wish
import com.davils.kiro.application.addon.navigation.stack.internal.rootRouterOf
import com.davils.kiro.application.addon.navigation.window.WindowGeometry
import com.davils.kiro.application.addon.navigation.window.WindowHandle
import com.davils.kiro.application.addon.navigation.window.WindowId
import com.davils.kiro.application.addon.navigation.window.WindowKind
import com.davils.kiro.application.addon.navigation.window.WindowState
import com.davils.kiro.application.core.controller.Controller
import com.davils.kiro.application.core.controller.ControllerLifetime
import com.davils.kiro.application.core.patience.Patience
import com.davils.kiro.translation.core.message.Message
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.collection.immutableList
import com.davils.kore.core.failure.isolated
import com.davils.kore.core.identity.UuidV7
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlin.reflect.safeCast
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

@OptIn(DavilsInternal::class)
internal class WindowHandleImpl(
    override val kind: WindowKind<*>,
    environment: WindowEnvironment,
    geometry: WindowGeometry? = null,
    override val parent: WindowId? = null,
) : WindowHandle {
    private val states: MutableStateFlow<WindowState> = MutableStateFlow(WindowState.Open)
    private val geometries: MutableStateFlow<WindowGeometry?> = MutableStateFlow(geometry)
    private val titles: MutableStateFlow<Message> = MutableStateFlow(Untitled)
    private val controller: MutableStateFlow<Controller?> = MutableStateFlow(null)
    private val lifetime: MutableStateFlow<ControllerLifetime?> = MutableStateFlow(null)
    private val requests: MutableSharedFlow<Unit> =
        MutableSharedFlow(extraBufferCapacity = 1, onBufferOverflow = BufferOverflow.DROP_OLDEST)

    override val id: WindowId = WindowId(UuidV7.random())

    val scope: CoroutineScope = childOf(environment.pages.scope)

    private val fixed: List<RedirectCondition> = environment.conditions + kind.conditions

    private val lookup: DestinationLookup =
        WindowDestinations(base = environment.pages.destinations, kind = kind, redirects = fixed)

    private val holding: Holding = Holding(destinations = lookup, fixed = fixed)

    private val confirmation: PendingConfirmation = PendingConfirmation(
        source = environment.pages.timing.source,
        rest = ANSWER_REST,
        isHidden = holding::isHidden,
    )

    val questions: Int get() = confirmation.questions

    val routing: RouterEnvironment = environment.pages.copy(
        scope = scope,
        destinations = lookup,
        observer = environment.observer.pagesOf(window = this, base = environment.pages.observer),
        confirmation = confirmation,
        window = this,
        homes = environment.pages.homes.copy(start = kind.startTarget()),
        holding = holding,
    )

    val router: PageRouterImpl = rootRouterOf(routing)

    val watcher: ConditionWatcher = ConditionWatcher(router = router, environment = routing, fixed = fixed)

    val isMain: Boolean = environment.isMain(kind)

    val isKept: Boolean = environment.isKept(kind)

    override val pages: PageRouter get() = router

    override val title: StateFlow<Message> = titles.asStateFlow()

    override val state: StateFlow<WindowState> = states.asStateFlow()

    override val focusRequests: SharedFlow<Unit> = requests.asSharedFlow()

    override val geometry: StateFlow<WindowGeometry?> = geometries.asStateFlow()

    val isClosing: Boolean get() = states.value != WindowState.Open

    init {
        scope.launch { router.stack.collectLatest(::follow) }
    }

    override fun <C : Controller> controllerOf(kind: WindowKind<C>): C? {
        val made = kind.controllerClass.safeCast(controller.value)
        return made.takeIf { kind === this.kind }
    }

    suspend fun begin(navigation: NavigationKind, wishes: List<Wish>): NavigationResult {
        val routes = wishes.map { wish -> wish.target.route }
        val opened = kind.open(WindowContextImpl(window = this, routes = routes.immutableList()))
        val cause = opened.fold(onSuccess = ::startFailureOf, onFailure = { failure -> failure })
        if (cause != null) {
            report(cause)
            return NavigationResult.Failed(stage = NavigationStage.Controller, cause = cause)
        }
        watcher.watch()
        return router.replace(kind = navigation, wishes = wishes)
    }

    fun requestFocus() {
        val _ = requests.tryEmit(Unit)
    }

    fun place(geometry: WindowGeometry) {
        geometries.value = geometry
    }

    fun beginClosing(): Boolean = states.compareAndSet(expect = WindowState.Open, update = WindowState.Closing)

    fun stayOpen() {
        val _ = states.compareAndSet(expect = WindowState.Closing, update = WindowState.Open)
    }

    suspend fun dispose(reason: LeaveReason) {
        states.value = WindowState.Closed
        router.closeAll(reason)
        lifetime.value?.let { found -> stop(found) }
        scope.cancel()
    }

    override fun toString(): String = "WindowHandle(${kind.id}, $id, ${states.value})"

    private fun startFailureOf(created: Controller): Throwable? {
        val owned = ControllerLifetime(controller = created, scope = scope, onFailure = ::report)
        controller.value = created
        lifetime.value = owned
        return isolated { owned.start() }.exceptionOrNull()
    }

    private suspend fun stop(owned: ControllerLifetime) {
        val stopped = Patience().wait(routing.timing.timeouts.close) { owned.stop() }
        val isCompleted = stopped?.isSuccess == true
        if (!isCompleted) report(stopped?.exceptionOrNull())
    }

    private fun report(cause: Throwable?) {
        routing.observer.contained(call = ForeignCall.Controller, destination = null, cause = cause)
    }

    private suspend fun follow(stack: BackStack) {
        val title = stack.page?.title
        if (title == null) {
            titles.value = Untitled
            return
        }
        title.collect { message -> titles.value = message }
    }

    private companion object {
        private val Untitled: Message = Message.of("")

        private val ANSWER_REST: Duration = 300.milliseconds

        fun childOf(parent: CoroutineScope): CoroutineScope {
            val context = parent.coroutineContext
            return CoroutineScope(context + SupervisorJob(context[Job]))
        }
    }
}
