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

@file:OptIn(DavilsInternal::class)

package com.davils.kiro.application.addon.navigation.internal

import com.davils.kaddon.core.addon.AddonContext
import com.davils.kaddon.core.extension.Extensions
import com.davils.kaddon.core.health.HealthStatus
import com.davils.kaddon.core.pipeline.Pipeline
import com.davils.kiro.application.addon.navigation.NavigationConfiguration
import com.davils.kiro.application.addon.navigation.Router
import com.davils.kiro.application.addon.navigation.appearance.AppearanceState
import com.davils.kiro.application.addon.navigation.appearance.internal.FollowedAppearance
import com.davils.kiro.application.addon.navigation.guard.LeaveReason
import com.davils.kiro.application.addon.navigation.guard.NavigationExchange
import com.davils.kiro.application.addon.navigation.guard.NavigationRequest
import com.davils.kiro.application.addon.navigation.input.NavigationActions
import com.davils.kiro.application.addon.navigation.link.Links
import com.davils.kiro.application.addon.navigation.link.internal.LinksImpl
import com.davils.kiro.application.addon.navigation.menu.Menu
import com.davils.kiro.application.addon.navigation.menu.MenuKey
import com.davils.kiro.application.addon.navigation.menu.MenuTree
import com.davils.kiro.application.addon.navigation.menu.internal.MenuRuns
import com.davils.kiro.application.addon.navigation.menu.internal.MenuTreeImpl
import com.davils.kiro.application.addon.navigation.route.Destination
import com.davils.kiro.application.addon.navigation.stack.internal.Homes
import com.davils.kiro.application.addon.navigation.stack.internal.RouterEnvironment
import com.davils.kiro.application.addon.navigation.stack.internal.Timing
import com.davils.kiro.application.addon.navigation.state.NavigationSnapshot
import com.davils.kiro.application.addon.navigation.state.SnapshotStore
import com.davils.kiro.application.addon.navigation.state.internal.Snapshots
import com.davils.kiro.application.addon.navigation.theme.ThemeCatalog
import com.davils.kiro.application.addon.navigation.theme.internal.FollowedThemes
import com.davils.kiro.application.addon.navigation.window.WindowExchange
import com.davils.kiro.application.addon.navigation.window.WindowHandle
import com.davils.kiro.application.addon.navigation.window.WindowId
import com.davils.kiro.application.addon.navigation.window.WindowKind
import com.davils.kiro.application.addon.navigation.window.WindowRequest
import com.davils.kiro.application.addon.navigation.window.WindowRouter
import com.davils.kiro.application.addon.navigation.window.internal.WindowEnvironment
import com.davils.kiro.application.addon.navigation.window.internal.WindowRouterImpl
import com.davils.kiro.application.addon.navigation.workspace.area.WorkspaceActions
import com.davils.kiro.application.addon.shortcut.keymap.Keymap
import com.davils.kiro.application.core.patience.Patience
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.outcome.fold
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.updateAndGet
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

internal class RouterImpl(
    private val context: AddonContext,
    private val configuration: NavigationConfiguration,
    navigation: Pipeline<NavigationRequest, NavigationExchange>,
    window: Pipeline<WindowRequest, WindowExchange>,
    private val kept: KeptState,
    shortcuts: () -> Keymap?,
) : Router {
    private val scope: CoroutineScope = CoroutineScope(
        context.scope.coroutineContext + SupervisorJob(context.scope.coroutineContext[Job]) + context.dispatcher,
    )
    private val catalog: Catalog = Catalog(configuration)
    private val telemetry: Telemetry = Telemetry(context)
    private val timeouts = configuration.timeouts
    private val router: WindowRouterImpl = WindowRouterImpl(
        WindowEnvironment(
            pages = RouterEnvironment(
                scope = scope,
                destinations = catalog,
                timing = Timing(timeouts = timeouts, source = context.timeSource),
                observer = telemetry.pages,
                pipeline = NavigationAdapter(pipeline = navigation, timeout = timeouts.pipeline, telemetry = telemetry),
                principal = configuration.principal,
                homes = Homes(fallback = configuration.fallback),
                overflow = configuration.overflow,
            ),
            kinds = catalog,
            main = configuration.kinds.firstOrNull(),
            platform = configuration.platform,
            pipeline = WindowAdapter(pipeline = window, timeout = timeouts.pipeline, telemetry = telemetry),
            observer = telemetry,
            exit = ::exit,
            closingLast = ::retain,
            conditions = configuration.conditions,
            directory = catalog,
        ),
    )
    private val snapshots: Snapshots = Snapshots(
        windows = router,
        resolver = { catalog.resolver },
        kinds = { catalog.kinds },
        fallback = configuration.fallback,
    )
    private val trees: MutableStateFlow<Map<TreeKey, MenuTreeImpl>> = MutableStateFlow(emptyMap())
    private val retained: MutableStateFlow<NavigationSnapshot?> = MutableStateFlow(null)

    private val storing: Patience = Patience()
    private val followed: FollowedAppearance = FollowedAppearance(kept.appearances)
    private val followedThemes: FollowedThemes = FollowedThemes(shelf = kept.themes, appearance = followed)

    private val store: SnapshotStore? get() = kept.store ?: configuration.store

    override val windows: WindowRouter = router

    private val keys: FollowedKeymap = FollowedKeymap(context = context, find = shortcuts)

    private val runs: MenuRuns = MenuRuns(scope)

    private val ready: MutableStateFlow<Boolean> = MutableStateFlow(false)

    override val keymap: Keymap? get() = keys.current

    override val appearance: AppearanceState = followed

    override val themes: ThemeCatalog = followedThemes

    override val destinations: StateFlow<List<Destination<*, *>>> = catalog.destinations

    override val links: Links = LinksImpl(
        resolver = { catalog.resolver },
        windows = router,
        kinds = { catalog.kinds },
        fallback = configuration.fallback,
        observer = telemetry,
    )

    fun follow(destinations: Extensions<Destination<*, *>>, kinds: Extensions<WindowKind<*>>, menus: Extensions<Menu>) {
        updated(
            destinations = destinations.values.value.map { found -> found.value },
            kinds = kinds.values.value.map { found -> found.value },
            menus = configuration.menuOrder.menusOf(menus.values.value),
        )
        val changes = combine(destinations.values, kinds.values, menus.values) { found, contributed, described ->
            Contribution(
                destinations = found.map { extension -> extension.value },
                kinds = contributed.map { extension -> extension.value },
                menus = configuration.menuOrder.menusOf(described),
            )
        }
        scope.launch {
            changes.collect { change ->
                updated(destinations = change.destinations, kinds = change.kinds, menus = change.menus)
                withdrawn()
            }
        }
        val _ = scope.launch { followed.follow() }
        val _ = scope.launch { followedThemes.follow() }
    }

    fun bind() {
        if (!keys.follow(scope)) telemetry.notFollowed()
        val changes = combine(keys.keymaps, catalog.shortcuts) { keymap, found -> keymap to found }
        val _ = scope.launch(start = CoroutineStart.UNDISPATCHED) {
            changes.collectLatest { [keymap, found] ->
                val isArranged = catalog.kinds.any { kind -> kind.workspace != null }
                val views = WorkspaceActions.ALL.takeIf { isArranged }.orEmpty()
                val registration = keymap?.register(NavigationActions.ALL + views + found.all)
                try {
                    awaitCancellation()
                } finally {
                    registration?.close()
                }
            }
        }
    }

    suspend fun opening() {
        val restored = store?.let { found -> restoredFrom(found) }.orEmpty()
        val first = configuration.kinds.firstOrNull()?.takeIf { restored.isEmpty() }
        val result = first?.let { kind -> router.open(kind = kind, route = null) }
        if (result?.isSuccess == false) telemetry.notOpened(result)
        ready.value = true
    }

    suspend fun close() {
        withContext(NonCancellable) {
            if (ready.value) save()
            router.closeByForce(windows = router.handles, reason = LeaveReason.Exit)
            telemetry.cutOff(runs.finish())
            scope.cancel()
        }
    }

    fun health(): HealthStatus = HealthStatus.Up.takeIf { catalog.isComplete() } ?: HealthStatus.Down

    override fun menuOf(window: WindowHandle, key: MenuKey): MenuTree? {
        val handle = router.handleOf(window)?.takeIf { found -> found.kind.shows(key) } ?: return null
        val id = TreeKey(window = handle.id, menu = key)
        val created = MenuTreeImpl(
            key = key,
            menus = catalog.menus,
            pages = handle.front,
            environment = handle.routing,
            runs = runs,
            window = handle,
            shortcuts = { entry -> catalog.shortcuts.value.of(entry) },
        )
        val open = router.all.map { found -> found.id }.toSet()
        val stored = trees.updateAndGet { found ->
            val kept = found.filterKeys { tree -> tree.window in open }
            kept + (id to (kept[id] ?: created))
        }
        val tree = stored.getValue(id)
        if (tree === created) tree.start()
        return tree
    }

    override fun snapshot(): NavigationSnapshot = snapshots.capture()

    override suspend fun save(): Boolean {
        val store = store ?: return false
        val current = snapshot()
        val text = (retained.value.takeIf { current.windows.isEmpty() } ?: current).text
        val saved = storing.wait(timeouts.store) { store.save(text) }
        if (saved?.isSuccess != true) {
            telemetry.storeFailed(
                operation = SAVE,
                cause = saved?.exceptionOrNull(),
            )
        }
        return saved?.isSuccess == true
    }

    override fun toString(): String = "Router(windows=${router.handles.size})"

    private fun updated(destinations: List<Destination<*, *>>, kinds: List<WindowKind<*>>, menus: List<Menu>) {
        catalog.update(destinations = destinations, kinds = kinds, menus = menus)
    }

    private suspend fun withdrawn() {
        val handles = router.handles
        val gone = handles.filterNot { handle -> catalog.isKnown(handle.kind) }
        router.closeByForce(windows = gone, reason = LeaveReason.Withdrawn)
        handles.filter { handle -> catalog.isKnown(handle.kind) }.forEach { handle -> handle.withdraw() }
    }

    private suspend fun restoredFrom(store: SnapshotStore): List<WindowHandle> {
        val loaded = storing.wait(timeouts.store) { store.load() }
        if (loaded?.isSuccess != true) {
            telemetry.storeFailed(
                operation = LOAD,
                cause = loaded?.exceptionOrNull(),
            )
        }
        val text = loaded?.getOrNull() ?: return emptyList()
        return NavigationSnapshot.parse(text).fold(
            onSuccess = { snapshot ->
                val restored = snapshots.restore(snapshot)
                telemetry.restored(restored.size)
                restored
            },
            onFailure = { refusal ->
                telemetry.refused(refusal)
                emptyList()
            },
        )
    }

    private fun retain() {
        retained.value = snapshot()
    }

    private fun exit() {
        val _ = scope.launch(start = CoroutineStart.UNDISPATCHED) { context.shutdown.initiate() }
    }

    private class TreeKey(val window: WindowId, val menu: MenuKey) {
        override fun equals(other: Any?): Boolean = other is TreeKey && other.window == window && other.menu == menu

        override fun hashCode(): Int = window.hashCode() * HASH_FACTOR + menu.hashCode()
    }

    private class Contribution(
        val destinations: List<Destination<*, *>>,
        val kinds: List<WindowKind<*>>,
        val menus: List<Menu>,
    )

    private companion object {
        const val SAVE: String = "save"
        const val LOAD: String = "load"
        const val HASH_FACTOR: Int = 31
    }
}
