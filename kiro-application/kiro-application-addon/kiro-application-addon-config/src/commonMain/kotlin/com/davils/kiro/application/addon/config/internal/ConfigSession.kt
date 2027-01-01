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

package com.davils.kiro.application.addon.config.internal

import com.davils.kaddon.core.addon.AddonContext
import com.davils.kaddon.core.extension.Extension
import com.davils.kaddon.core.extension.Extensions
import com.davils.kaddon.core.health.HealthStatus
import com.davils.katalog.core.FileSystem
import com.davils.katalog.core.path.Path
import com.davils.kiro.application.addon.config.ConfigConfiguration
import com.davils.kiro.application.addon.config.ConfigDeclaration
import com.davils.kiro.application.addon.config.Configs
import com.davils.kiro.application.addon.config.OnInvalidText
import com.davils.kiro.application.addon.config.items.ConfigItemOrigin
import com.davils.kiro.application.addon.config.items.internal.OpenItems
import com.davils.kiro.application.addon.config.items.internal.Shelf
import com.davils.konfig.core.origin.ConfigScope
import com.davils.konfig.store.Config
import com.davils.konfig.store.ConfigOpenException
import com.davils.konfig.store.ConfigStore
import com.davils.konfig.store.OpeningBuilder
import com.davils.konfig.store.ScopeBuilder
import com.davils.konfig.store.configStore
import com.davils.konfig.store.storage.ConfigStorage
import com.davils.konfig.store.storage.fileStorage
import com.davils.kore.core.failure.attempted
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.getAndUpdate
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

private const val STATE: String = "konfig/"

internal class ConfigSession(
    private val configuration: ConfigConfiguration,
    private val contributed: Extensions<ConfigDeclaration<*>>,
) {
    private val current: MutableStateFlow<Running?> = MutableStateFlow(null)

    suspend fun open(context: AddonContext, files: FileSystem): Configs {
        val running = runningOf(context, files)
        val started = attempted { running.begin() }
        started.onFailure { _ -> running.close() }
        started.getOrThrow()
        current.value = running
        return running.live
    }

    fun health(): HealthStatus = current.value?.health() ?: HealthStatus.Down

    suspend fun close() {
        val running = current.getAndUpdate { null }
        running?.close()
    }

    private fun runningOf(context: AddonContext, files: FileSystem): Running {
        val log = ConfigLog(context.logger)
        val environment = configuration.environment
        val configs = OpenConfigs(ActiveProfiles.of(profiles = configuration.profiles, environment = environment))
        val hasProfiles = configuration.profiles.names.isNotEmpty()
        val places = Places(files = files, hasProfiles = hasProfiles, log = log)
        val texts = LastGoodStorage(storage = storageOf(files, places), isFailing = configs::isFailing)
        val followed = storeOf(context = context, kept = texts, isFollowing = true)
        return Running(
            context = context,
            configs = configs,
            places = places,
            log = log,
            policyFirst = PolicyFirst(storage = texts, log = log),
            followed = followed,
            settled = storeOf(context = context, kept = storageOf(files, places), isFollowing = false),
            shelves = sharedShelvesOf(context = context, files = files, places = places) +
                (ConfigItemOrigin.User to Shelf(store = followed, texts = texts)),
        )
    }

    private fun sharedShelvesOf(
        context: AddonContext,
        files: FileSystem,
        places: Places,
    ): Map<ConfigItemOrigin, Shelf> {
        if (configuration.allItems.isEmpty()) return emptyMap()
        val origins = mapOf(Places.SYSTEM to ConfigItemOrigin.System, Places.POLICY to ConfigItemOrigin.Policy)
        return places.shared.associate { root ->
            val kept = fileStorage(
                fileSystem = files,
                root = root,
                state = Path.parse("state://$STATE"),
                shared = listOf(root),
            )
            val texts = LastGoodStorage(storage = kept, isFailing = { _ -> false })
            val store = storeOf(context = context, kept = texts, isFollowing = true)
            origins.getValue(root.scheme.value) to Shelf(store = store, texts = texts)
        }
    }

    private fun storageOf(files: FileSystem, places: Places): ConfigStorage = fileStorage(
        fileSystem = files,
        root = Path.parse("${Places.CONFIG}://"),
        state = Path.parse("state://$STATE"),
        shared = places.shared,
    )

    private fun storeOf(context: AddonContext, kept: ConfigStorage, isFollowing: Boolean): ConfigStore =
        configStore(context.scope) {
            storage = kept
            environment = configuration.environment
            events = context.events
            meters = context.meters
            logger = context.logger
            clock = context.clock
            isWatching = isFollowing
            secrets { configuration.resolve(this) }
        }

    private inner class Running(
        private val context: AddonContext,
        private val configs: OpenConfigs,
        private val places: Places,
        private val log: ConfigLog,
        private val policyFirst: PolicyFirst,
        private val followed: ConfigStore,
        private val settled: ConfigStore,
        shelves: Map<ConfigItemOrigin, Shelf>,
    ) {
        private val items: OpenItems = OpenItems(shelves)
        private val faults: ConfigFaults =
            ConfigFaults(configs = configs, items = items, texts = policyFirst)
        val live: LiveConfigs =
            LiveConfigs(opened = configs, items = items, policyFirst = policyFirst, found = faults)
        private val owners: MutableMap<String, ConfigDeclaration<*>> = mutableMapOf()
        private val observers: MutableMap<String, Job> = mutableMapOf()

        suspend fun begin() {
            val extensions = contributed.values.value
            val declared = configuration.all + extensions.map { extension -> extension.value }
            declared.forEach { declaration -> val _ = opened(declaration).getOrThrow() }
            configuration.allItems.forEach { declaration -> items.open(declaration) }
            items.all.forEach { opened -> faults.check(opened) }
            configuration.connectors.forEach { connector -> connector.start(context = context, configs = live) }
            log.opened(
                configurations = configs.all.size,
                profiles = configs.profiles,
                isEnforced = configs.all.any(SharedTexts::isEnforced),
            )
            val _ = context.scope.launch { follow(extensions) }
            val _ = context.scope.launch { policyFirst.follow(context.events, configs::openOf) }
            val _ = context.scope.launch { faults.follow(context.events) }
            items.all.forEach { opened -> val _ = context.scope.launch { opened.follow { faults.check(opened) } } }
        }

        fun health(): HealthStatus {
            val isApplied = configuration.connectors.all { connector -> connector.isApplied }
            val isStale = configs.all.any { config -> config.isDegraded || policyFirst.isHolding(config.definition.id) }
            val isCurrent = !isStale && !configs.hasFailed
            val isPlaced = configs.all.none(SharedTexts::isMisplaced)
            return HealthStatus.Up.takeIf { isApplied && isCurrent && isPlaced } ?: HealthStatus.Degraded
        }

        suspend fun close() {
            followed.close()
            settled.close()
            items.close()
        }

        private suspend fun follow(begun: List<Extension<ConfigDeclaration<*>>>) {
            var known = begun.map { extension -> extension.value }
            contributed.values.collect { extensions ->
                val next = extensions.map { extension -> extension.value }
                (known - next.toSet()).forEach { gone -> withdrawn(gone) }
                (next - known.toSet()).forEach { added -> val _ = opened(added) }
                known = next
            }
        }

        private suspend fun withdrawn(declaration: ConfigDeclaration<*>) {
            val id = declaration.definition.id
            if (owners[id] !== declaration) return
            val _ = owners.remove(id)
            observers.remove(id)?.cancel()
            configs.remove(id)?.close()
            policyFirst.closed(id)
            faults.check(id)
        }

        private suspend fun <T> opened(declaration: ConfigDeclaration<T>): Result<Config<T>> {
            val definition = declaration.definition
            val isTaken = configs.find(definition) != null
            val result = attempted {
                check(!isTaken) { "The configuration ${definition.id} is declared twice" }
                places.settle(declaration)
                places.rename(declaration, configs.profiles)
                places.compare(declaration, configs.profiles)
                val store = followed.takeIf { declaration.isFollowed } ?: settled
                store.openOrThrow(definition = definition, defaults = declaration.defaults) { describe(declaration) }
            }
            if (!isTaken) {
                owners[definition.id] = declaration
                configs.put(definition.id, result)
            }
            result.onSuccess { config ->
                if (declaration.isFollowed) {
                    policyFirst.opened(config, places.namesOf(declaration, configs.profiles))
                }
                announce(config, declaration)
                faults.check(definition.id)
            }
            result.onFailure { failure -> log.refused(configuration = definition.id, outcome = outcomeOf(failure)) }
            return result
        }

        private fun announce(config: Config<*>, declaration: ConfigDeclaration<*>) {
            observers[config.definition.id] = context.scope.launch {
                val _ = launch { located(config, declaration) }
                config.pendingRestart.drop(1).collect { values ->
                    if (values.isNotEmpty()) log.waiting(configuration = config.definition.id, values = values.size)
                }
            }
        }

        private suspend fun located(config: Config<*>, declaration: ConfigDeclaration<*>) {
            val misplaced = config.value.map { _ -> SharedTexts.misplacedOf(config) }
            misplaced.distinctUntilChanged().collect { texts ->
                texts.forEach { [scheme, found] ->
                    log.misplaced(
                        configuration = config.definition.id,
                        place = "$scheme://${places.of(declaration)}",
                        found = found,
                    )
                }
            }
        }

        private fun outcomeOf(failure: Throwable): String {
            val shown: Any = (failure as? ConfigOpenException)?.opening ?: failure
            return shown::class.simpleName.orEmpty()
        }

        private fun OpeningBuilder.describe(declaration: ConfigDeclaration<*>) {
            val place = places.of(declaration)
            if (places.hasSystem) {
                elsewhere(scheme = Places.SYSTEM, declaration = declaration) { isReadOnly = true }
                scope(ConfigScope.System, "${Places.SYSTEM}://$place") { isReadOnly = true }
            }
            scope(ConfigScope.User, place)
            if (places.hasPolicy) {
                elsewhere(scheme = Places.POLICY, declaration = declaration) { isEnforced = true }
                scope(ConfigScope(Places.POLICY), "${Places.POLICY}://$place") { isEnforced = true }
            }
            if (declaration.isProfiled) configs.profiles.forEach { profile -> profiles(profile) }
            environmentPrefix = declaration.environmentPrefix
            isDegradedAllowed = declaration.onInvalid == OnInvalidText.Defaults
            onNewer = declaration.onNewer
        }

        private fun OpeningBuilder.elsewhere(
            scheme: String,
            declaration: ConfigDeclaration<*>,
            describe: ScopeBuilder.() -> Unit,
        ) {
            places.elsewhereOf(declaration).forEachIndexed { index, place ->
                scope(SharedTexts.elsewhere(scheme = scheme, index = index), "$scheme://$place", describe)
            }
        }
    }
}
