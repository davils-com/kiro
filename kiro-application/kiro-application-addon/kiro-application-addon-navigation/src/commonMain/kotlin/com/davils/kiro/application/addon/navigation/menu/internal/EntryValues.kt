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

package com.davils.kiro.application.addon.navigation.menu.internal

import com.davils.kiro.application.core.domain.LiveValue
import com.davils.kore.core.failure.isolated
import kotlinx.coroutines.flow.Flow

internal class EntryValues(
    private val enabled: LiveValue<Boolean>? = null,
    private val on: LiveValue<Boolean>? = null,
    private val live: LiveEntries<*>? = null,
    private val isBroken: Boolean = false,
) {
    val changes: List<Flow<Any?>> = listOfNotNull(enabled?.changes, on?.changes, live?.run { items.changes })

    fun read(onFailure: (Throwable) -> Unit): EntryState {
        val found = isolated {
            val isEnabled = !isBroken && enabled?.current() != false
            EntryState(isEnabled = isEnabled, isOn = on?.current() == true)
        }
        found.onFailure(onFailure)
        return found.getOrDefault(EntryState(isEnabled = false, isOn = false))
    }

    fun entries(onFailure: (Throwable) -> Unit): List<MenuEntry> {
        val found = isolated { live?.current(onFailure).orEmpty() }
        found.onFailure(onFailure)
        return found.getOrDefault(emptyList())
    }

    override fun toString(): String = "EntryValues(changes=${changes.size}, broken=$isBroken)"

    companion object {
        val Fixed: EntryValues = EntryValues()

        val Broken: EntryValues = EntryValues(isBroken = true)
    }
}
