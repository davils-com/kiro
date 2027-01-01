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
        val texts = names.value[config.definition.id] ?: return
        applying.withLock { apply(config, texts) }
    }

    fun isHolding(id: String): Boolean = names.value[id]?.let { texts -> storage.isHolding(texts.ofUser) } == true

    fun isNewer(config: Config<*>): Boolean {
        val texts = names.value[config.definition.id] ?: return false
        return storage.isNewer(names = texts.all, version = config.definition.version)
    }

    suspend fun follow(events: EventBus, configOf: (String) -> Config<*>?) {
        events[ConfigEvent.TOPIC].events().collect { envelope ->
            val event = envelope.payload
            val isRead = event is ConfigEvent.ReloadFailed || event is ConfigEvent.Reloaded
            val config = event.definition.takeIf { isRead }?.let(configOf)
            if (config != null) applying.withLock { retry(config) }
        }
    }

    private suspend fun retry(config: Config<*>) {
        val id = config.definition.id
        val texts = names.value[id] ?: return
        val isTried = attempts.value[id] == storage.fingerprintOf(texts.all)
        if (!isTried) apply(config, texts)
    }

    private suspend fun apply(config: Config<*>, texts: TextNames) {
        var isSettled = false
        while (!isSettled) isSettled = settle(config, texts)
        attempts.update { current -> current + (config.definition.id to storage.fingerprintOf(texts.all)) }
    }

    private suspend fun settle(config: Config<*>, texts: TextNames): Boolean {
        storage.release(texts.ofUser)
        val _ = config.reload()
        val tried = storage.fingerprintOf(texts.all)
        if (!config.isDegraded || !storage.hold(texts.ofUser)) return true
        val _ = config.reload()
        val isHeld = !config.isDegraded
        if (!isHeld) storage.release(texts.ofUser)
        val isSettled = storage.fingerprintOf(texts.all) == tried
        if (isSettled && isHeld) log.held(config.definition.id)
        return isSettled
    }
}
