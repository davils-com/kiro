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

import com.davils.konfetti.core.EventBus
import com.davils.konfig.store.Config
import com.davils.konfig.store.ConfigEvent
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

internal class PolicyFirst(private val storage: LastGoodStorage, private val log: ConfigLog) {
    private val attempts: MutableStateFlow<Map<String, Map<String, String?>>> = MutableStateFlow(emptyMap())
    private val names: MutableStateFlow<Map<String, TextNames>> = MutableStateFlow(emptyMap())
    private val applying: Mutex = Mutex()

    fun opened(config: Config<*>, texts: TextNames) {
        val id = config.definition.id
        if (!config.isDegraded) storage.accept(texts.ofUser)
        names.update { current -> current + (id to texts) }
        attempts.update { current -> current + (id to storage.fingerprintOf(texts.all)) }
    }

    fun closed(id: String) {
        names.update { current -> current - id }
        attempts.update { current -> current - id }
    }

    suspend fun renew(config: Config<*>) {
        val id = config.definition.id
        val texts = names.value[id] ?: return
        applying.withLock {
            storage.release(texts.ofUser)
            apply(config, texts)
            attempts.update { current -> current + (id to storage.fingerprintOf(texts.all)) }
        }
    }

    fun isHolding(id: String): Boolean = names.value[id]?.let { texts -> storage.isHolding(texts.ofUser) } == true

    fun isNewer(config: Config<*>): Boolean {
        val texts = names.value[config.definition.id] ?: return false
        return storage.isNewer(names = texts.all, version = config.definition.version)
    }

    suspend fun follow(events: EventBus, configOf: (String) -> Config<*>?) {
        events[ConfigEvent.TOPIC].events().collect { envelope ->
            val failed = envelope.payload as? ConfigEvent.ReloadFailed
            val config = failed?.let { event -> configOf(event.definition) }
            if (config != null) applying.withLock { retry(config) }
        }
    }

    private suspend fun retry(config: Config<*>) {
        val id = config.definition.id
        val texts = names.value[id] ?: return
        val fingerprint = storage.fingerprintOf(texts.all)
        val isTried = attempts.value[id] == fingerprint
        attempts.update { current -> current + (id to fingerprint) }
        if (!isTried) apply(config, texts)
    }

    private suspend fun apply(config: Config<*>, texts: TextNames) {
        val _ = config.reload()
        if (!config.isDegraded || !storage.hold(texts.ofUser)) return
        val _ = config.reload()
        if (config.isDegraded) return storage.release(texts.ofUser)
        log.held(config.definition.id)
    }
}
