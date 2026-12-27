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
import java.util.concurrent.ConcurrentHashMap

internal class Claims(private val onChange: () -> Unit) {
    private val claimed: MutableSet<SystemCapability> = ConcurrentHashMap.newKeySet()

    val all: Set<SystemCapability> get() = claimed.toSet()

    fun add(vararg capabilities: SystemCapability) {
        if (claimed.addAll(capabilities.toList())) onChange()
    }

    fun set(capability: SystemCapability, isOffered: Boolean) {
        if (isOffered) return add(capability)
        if (claimed.remove(capability)) onChange()
    }

    override fun toString(): String = "Claims(${claimed.size})"
}
