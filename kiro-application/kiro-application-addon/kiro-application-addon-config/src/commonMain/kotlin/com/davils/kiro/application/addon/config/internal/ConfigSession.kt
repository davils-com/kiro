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
import com.davils.kiro.application.addon.config.ConfigConfiguration
import com.davils.kiro.application.addon.config.ConfigDeclaration
import com.davils.kiro.application.addon.config.Configs
import com.davils.kiro.application.addon.config.OnInvalidText
import com.davils.konfig.core.origin.ConfigScope
import com.davils.konfig.store.Config
import com.davils.konfig.store.ConfigOpenException
import com.davils.konfig.store.ConfigStore
import com.davils.konfig.store.OpeningBuilder
import com.davils.konfig.store.configStore
import com.davils.kore.core.failure.attempted
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.getAndUpdate
import kotlinx.coroutines.launch

private val ENFORCED: ConfigScope = ConfigScope(Places.POLICY)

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
        return running.configs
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
        return Running(
            context = context,
            configs = configs,
            places = places,
            log = log,
            followed = storeOf(context = context, files = files, places = places, isFollowing = true),
            settled = storeOf(context = context, files = files, places = places, isFollowing = false),
        )
    }

    private fun storeOf(context: AddonContext, files: FileSystem, places: Places, isFollowing: Boolean): ConfigStore =
        configStore(context.scope) {
            inFiles(files, shared = places.shared)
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
        val configs: OpenConfigs,
        private val places: Places,
        private val log: ConfigLog,
        private val followed: ConfigStore,
        private val settled: ConfigStore,
    ) {
        private val owners: MutableMap<String, ConfigDeclaration<*>> = mutableMapOf()

        suspend fun begin() {
            val extensions = contributed.values.value
            val declared = configuration.all + extensions.map { extension -> extension.value }
            declared.forEach { declaration -> val _ = opened(declaration).getOrThrow() }
            configuration.connectors.forEach { connector -> connector.start(context = context, configs = configs) }
            log.opened(
                configurations = configs.all.size,
                profiles = configs.profiles,
                isEnforced = places.isEnforcing(),
            )
            val _ = context.scope.launch { follow(extensions) }
        }

        fun health(): HealthStatus {
            val isApplied = configuration.connectors.all { connector -> connector.isApplied }
            val isCurrent = configs.all.none { config -> config.isDegraded } && !configs.hasFailed
            return HealthStatus.Up.takeIf { isApplied && isCurrent } ?: HealthStatus.Degraded
        }

        suspend fun close() {
            followed.close()
            settled.close()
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
            configs.remove(id)?.close()
        }

        private suspend fun <T> opened(declaration: ConfigDeclaration<T>): Result<Config<T>> {
            val definition = declaration.definition
            val isTaken = configs.find(definition) != null
            val result = attempted {
                check(!isTaken) { "The configuration ${definition.id} is declared twice" }
                places.settle(declaration)
                val store = followed.takeIf { declaration.isFollowed } ?: settled
                store.openOrThrow(definition = definition, defaults = declaration.defaults) { describe(declaration) }
            }
            if (!isTaken) {
                owners[definition.id] = declaration
                configs.put(definition.id, result)
            }
            result.onSuccess(::announce)
            result.onFailure { failure -> log.refused(configuration = definition.id, outcome = outcomeOf(failure)) }
            return result
        }

        private fun announce(config: Config<*>) {
            val _ = context.scope.launch {
                config.pendingRestart.drop(1).collect { values ->
                    if (values.isNotEmpty()) log.waiting(configuration = config.definition.id, values = values.size)
                }
            }
        }

        private fun outcomeOf(failure: Throwable): String {
            val shown: Any = (failure as? ConfigOpenException)?.opening ?: failure
            return shown::class.simpleName.orEmpty()
        }

        private fun OpeningBuilder.describe(declaration: ConfigDeclaration<*>) {
            val place = places.of(declaration)
            if (places.hasSystem) scope(ConfigScope.System, "${Places.SYSTEM}://$place") { isReadOnly = true }
            scope(ConfigScope.User, place)
            if (places.hasPolicy) scope(ENFORCED, "${Places.POLICY}://$place") { isEnforced = true }
            if (declaration.isProfiled) configs.profiles.forEach { profile -> profiles(profile) }
            environmentPrefix = declaration.environmentPrefix
            isDegradedAllowed = declaration.onInvalid == OnInvalidText.Defaults
        }
    }
}
