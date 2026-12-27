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

package com.davils.kiro.application.addon.instance.config.internal

import com.davils.kaddon.core.addon.AddonContext
import com.davils.kaddon.core.extension.Cardinality
import com.davils.kaddon.core.extension.ExtensionPoint
import com.davils.kaddon.core.extension.extensionPoint
import com.davils.katalog.core.FileSystem
import com.davils.katalog.core.exists
import com.davils.katalog.core.file.getOrNull
import com.davils.katalog.core.file.getOrThrow
import com.davils.katalog.core.path.Path
import com.davils.katalog.core.path.Scheme
import com.davils.katalog.core.readText
import com.davils.kiro.application.addon.config.ConfigConfiguration
import com.davils.kiro.application.addon.instance.internal.Policy
import com.davils.konfig.core.origin.ConfigScope
import com.davils.konfig.store.ConfigStore
import com.davils.konfig.store.OpeningBuilder
import com.davils.konfig.store.configStore
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.withContext

private const val FLAT: String = "instance.yaml"

private const val FOLDED: String = "instance/instance.yaml"

private const val USER: String = "config"

private const val SYSTEM: String = "system"

private const val POLICY: String = "policy"

private const val EXTENSION: String = ".yaml"

private const val ELSEWHERE: String = "-elsewhere"

private const val SEPARATOR: Char = ','

internal val InstanceSources: ExtensionPoint<InstanceSource> =
    extensionPoint(name = "kiro.instance.sources") { cardinality = Cardinality.Single }

internal class InstanceSource(
    private val configuration: ConfigConfiguration,
    private val environmentPrefix: String?,
) {
    private val read: MutableStateFlow<InstanceSettings?> = MutableStateFlow(null)

    suspend fun policy(context: AddonContext, files: FileSystem): Policy {
        val store = configStore(context.scope) {
            inFiles(files, shared = sharedOf(files))
            environment = configuration.environment
            clock = context.clock
            isWatching = false
        }
        try {
            val settings = settingsOf(store, files)
            read.value = settings
            return settings.toPolicy()
        } finally {
            withContext(NonCancellable) { store.close() }
        }
    }

    fun isRead(settings: InstanceSettings): Boolean = read.value == settings

    override fun toString(): String = "InstanceSource"

    private suspend fun settingsOf(store: ConfigStore, files: FileSystem): InstanceSettings {
        val place = FOLDED.takeIf { _ -> configuration.profiles.names.isNotEmpty() } ?: FLAT
        val other = otherOf(place)
        val own = other.takeIf { _ -> isThere(files, other) && !isThere(files, place) } ?: place
        val profiles = profiles()
        compare(files = files, place = place, other = other, profiles = profiles)
        val config = store.openOrThrow(instanceConfiguration) {
            shared(files = files, scheme = SYSTEM, place = place, other = other)
            scope(ConfigScope.User, own) { isReadOnly = true }
            shared(files = files, scheme = POLICY, place = place, other = other)
            profiles.forEach { profile -> profiles(profile) }
            environmentPrefix = this@InstanceSource.environmentPrefix
        }
        return config.value.value
    }

    private fun otherOf(place: String): String = listOf(FLAT, FOLDED).single { candidate -> candidate != place }

    private suspend fun compare(files: FileSystem, place: String, other: String, profiles: List<String>) {
        val endings = listOf(EXTENSION) + profiles.map { profile -> ".$profile$EXTENSION" }
        val schemes = listOf(SYSTEM, POLICY).filter { scheme -> isMounted(files, scheme) }
        val texts = schemes.flatMap { scheme -> endings.map { ending -> scheme to ending } }
        texts.forEach { [scheme, ending] ->
            val paths = listOf(place, other).map { text -> "$scheme://${text.removeSuffix(EXTENSION)}$ending" }
            val found = paths.mapNotNull { path -> files.readText(Path.parse(path)).getOrNull() }
            check(found.distinct().size < 2) { "The instance has different texts at ${paths.joinToString(" and ")}" }
        }
    }

    private suspend fun isThere(files: FileSystem, place: String): Boolean =
        files.exists(Path.parse("$USER://$place")).getOrThrow()

    private fun OpeningBuilder.shared(files: FileSystem, scheme: String, place: String, other: String) {
        if (!isMounted(files, scheme)) return
        listOf("$scheme$ELSEWHERE" to other, scheme to place).forEach { [name, text] ->
            scope(ConfigScope(name), "$scheme://$text") {
                isReadOnly = true
                isEnforced = scheme == POLICY
            }
        }
    }

    private fun profiles(): List<String> {
        val declared = configuration.profiles
        val text = declared.environment?.let(configuration.environment::variable) ?: return declared.active
        val named = text.split(SEPARATOR).map(String::trim)
        val active = named.filter(String::isNotEmpty)
        val isDeclared = declared.names.containsAll(active) && active.distinct().size == active.size
        check(isDeclared) { "The environment names a profile twice or one that is not declared" }
        return active
    }

    private fun sharedOf(files: FileSystem): List<Path> {
        val mounted = listOf(SYSTEM, POLICY).filter { scheme -> isMounted(files, scheme) }
        return mounted.map { scheme -> Path.parse("$scheme://") }
    }

    private fun isMounted(files: FileSystem, scheme: String): Boolean = files.mount(Scheme.of(scheme)) != null
}
