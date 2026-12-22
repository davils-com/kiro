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

package com.davils.kiro.application.addon.system.internal

import com.davils.kiro.application.addon.system.SystemCapability
import com.davils.kore.core.failure.isolated

internal class Listeners(private val page: BrowserPage) {
    private val listening: MutableList<AutoCloseable> = mutableListOf()
    private val claimed: MutableSet<SystemCapability> = mutableSetOf()

    val capabilities: Set<SystemCapability> get() = claimed.toSet()

    fun on(event: PageEvent, listener: () -> Unit) {
        val added = page.listen(event.target, event.type) { isKept ->
            if (!isKept) {
                val _ = isolated(listener)
            }
        } ?: return
        listening += added
        claimed += event.capability
    }

    fun claim(capability: SystemCapability) {
        claimed += capability
    }

    fun close() {
        listening.forEach { listener -> val _ = isolated { listener.close() } }
        listening.clear()
    }

    override fun toString(): String = "Listeners(${listening.size})"
}
