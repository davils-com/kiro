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
import com.davils.kiro.application.addon.navigation.stack.Entry
import com.davils.kiro.application.addon.navigation.stack.NavigationResult
import com.davils.kiro.application.addon.navigation.stack.NavigationStage
import com.davils.kiro.application.addon.navigation.stack.internal.ConditionWatcher
import com.davils.kiro.application.addon.navigation.stack.internal.DestinationLookup
import com.davils.kiro.application.addon.navigation.stack.internal.ForeignCall
import com.davils.kiro.application.addon.navigation.stack.internal.Holding
import com.davils.kiro.application.addon.navigation.stack.internal.PageRouterImpl
import com.davils.kiro.application.addon.navigation.stack.internal.RouterEnvironment
import com.davils.kiro.application.addon.navigation.stack.internal.TargetRouter
import com.davils.kiro.application.addon.navigation.stack.internal.Wish
import com.davils.kiro.application.addon.navigation.stack.internal.child
import com.davils.kiro.application.addon.navigation.stack.internal.rootRouterOf
import com.davils.kiro.application.addon.navigation.window.WindowGeometry
import com.davils.kiro.application.addon.navigation.window.WindowId
import com.davils.kiro.application.addon.navigation.window.WindowKind
import com.davils.kiro.application.addon.navigation.workspace.WorkspaceStore
import com.davils.kiro.application.addon.navigation.workspace.internal.WorkspaceImpl
import com.davils.kiro.application.addon.navigation.workspace.internal.WorkspaceWindows
import com.davils.kiro.application.core.controller.Controller
import com.davils.kiro.application.core.controller.ControllerLifetime
import com.davils.kiro.application.core.patience.Patience
import com.davils.kiro.translation.core.message.Message
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.collection.immutableList
import com.davils.kore.core.failure.isolated
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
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
    windows: WorkspaceWindows,
    geometry: WindowGeometry? = null,
    over: OpenWindow? = null,
) : OpenWindow(geometry) {
    private val titles: MutableStateFlow<Message> = MutableStateFlow(Untitled)
    private val controller: MutableStateFlow<Controller?> = MutableStateFlow(null)
    private val lifetime: MutableStateFlow<ControllerLifetime?> = MutableStateFlow(null)

    override val scope: CoroutineScope = environment.pages.scope.child()

    private val fixed: List<RedirectCondition> = environment.conditions + kind.conditions

    private val lookup: DestinationLookup =
        WindowDestinations(base = environment.pages.destinations, kind = kind, redirects = fixed)

    private val holding: Holding = Holding(destinations = lookup, fixed = fixed)

    private val confirmation: PendingConfirmation = PendingConfirmation(
        source = environment.pages.timing.source,
        rest = ANSWER_REST,
        isHidden = ::isHidden,
    )

    override val questions: Int get() = confirmation.questions

    override val routing: RouterEnvironment = environment.pages.copy(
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

    override val host: WindowHandleImpl get() = this

    override val parent: WindowId? = over?.id

    override val owner: WindowId? = over?.run { host.id }

    override val isMain: Boolean = environment.isMain(kind)

    override val isKept: Boolean = environment.isKept(kind)

    override val workspace: WorkspaceImpl? = kind.workspace?.let { settings ->
        WorkspaceImpl(settings = settings, host = this, environment = environment, windows = windows)
    }

    private val keeper: GeometryKeeper = GeometryKeeper(
        memory = kind.memory,
        timeout = environment.pages.timing.timeouts.store,
        observer = environment.observer,
    )

    override val front: TargetRouter get() = workspace?.front ?: router

    override val title: StateFlow<Message> = workspace?.run { front.title } ?: titles.asStateFlow()

    val rootTitle: Message get() = titles.value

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
        recall()
        watcher.watch()
        return workspace?.begin(store = storeOf(), navigation = navigation, wishes = wishes)
            ?: router.replace(kind = navigation, wishes = wishes)
    }

    fun start() {
        watcher.start()
        keeper.start(scope)
        workspace?.start()
    }

    override fun place(geometry: WindowGeometry) {
        super.place(geometry)
        keeper.report(geometry)
    }

    suspend fun withdraw() {
        router.withdraw()
        workspace?.refresh()
    }

    override suspend fun asked(reason: LeaveReason): NavigationResult? =
        router.asked(reason) ?: workspace?.asked(reason)

    override suspend fun dispose(reason: LeaveReason) {
        end()
        keeper.finish()
        workspace?.finish(reason)
        router.closeAll(reason)
        lifetime.value?.let { found -> stop(found) }
        scope.cancel()
    }

    private fun isHidden(entry: Entry): Boolean = workspace?.hides(entry) ?: holding.isHidden(entry)

    private suspend fun recall() {
        val found = controller.value.takeIf { isKept }?.let(kind::placesOf)
        found?.onFailure(::report)
        val kept = found?.getOrNull()?.let { store -> keeper.load(store) } ?: return
        super.place(kept)
    }

    private fun storeOf(): WorkspaceStore? {
        val found = controller.value?.let(kind::storeOf)
        found?.onFailure(::report)
        return found?.getOrNull()
    }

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
            retitled(Untitled)
            return
        }
        title.collect(::retitled)
    }

    private fun retitled(message: Message) {
        titles.value = message
        workspace?.retitled()
    }

    private companion object {
        private val Untitled: Message = Message.of("")

        private val ANSWER_REST: Duration = 300.milliseconds
    }
}
