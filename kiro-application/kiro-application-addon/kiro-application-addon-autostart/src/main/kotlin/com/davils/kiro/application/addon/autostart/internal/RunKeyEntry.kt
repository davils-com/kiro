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

package com.davils.kiro.application.addon.autostart.internal

import com.davils.kiro.application.addon.autostart.AutostartFailure
import com.davils.kiro.platform.foreign.windows.Registry
import com.davils.kiro.platform.foreign.windows.RegistryRoot
import com.davils.kiro.platform.foreign.windows.RegistryValue
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.failure.attempted
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import com.davils.kiro.application.addon.instance.Limits as InstanceLimits

private const val DISABLED_BIT: Int = 1

internal class RunKeyEntry(
    private val registry: Registry,
    private val name: String,
    override val launcher: String,
    private val dispatcher: CoroutineDispatcher,
) : Entry {
    private val command: String? = RunCommands.of(launcher)

    override suspend fun read(): Reading = guarded(::readingOf)

    override suspend fun write(): Reading {
        val text = command ?: return Reading.Failed(AutostartFailure.InvalidLauncher)
        return guarded {
            registry.write(RUN, name, RegistryValue.Text(text))
            Reading.DisabledByUser.takeIf { isTurnedOff() } ?: Reading.Ours
        }
    }

    override suspend fun remove(): Reading = guarded {
        val _ = registry.delete(RUN, name)
        Reading.Absent
    }

    override suspend fun allow(): Reading {
        val allowed = guarded {
            val _ = registry.delete(APPROVED, name)
            Reading.Absent
        }
        return allowed.takeIf { allowed is Reading.Failed } ?: write()
    }

    override fun toString(): String = "RunKeyEntry"

    private fun readingOf(): Reading {
        if (registry.read(RegistryRoot.LocalMachine, RUN, name) != null) return Reading.Managed
        return registry.read(RegistryRoot.CurrentUser, RUN, name)?.let(::readingOf) ?: Reading.Absent
    }

    private fun readingOf(value: RegistryValue): Reading {
        val text = (value as? RegistryValue.Text)?.value.orEmpty()
        if (text.endsWith(" ${InstanceLimits.AUTOSTART_ARGUMENT}") && isTurnedOff()) return Reading.DisabledByUser
        return Reading.Ours.takeIf { value == command?.let(RegistryValue::Text) } ?: Reading.Foreign
    }

    private fun isTurnedOff(): Boolean {
        val approval = registry.read(RegistryRoot.CurrentUser, APPROVED, name) as? RegistryValue.Binary
        val first = approval?.bytes?.firstOrNull()?.toInt() ?: return false
        return first and DISABLED_BIT == DISABLED_BIT
    }

    private suspend fun guarded(block: () -> Reading): Reading = withContext(dispatcher) {
        attempted { block() }.getOrNull() ?: Reading.Failed(AutostartFailure.Registry)
    }

    companion object {
        const val RUN: String = """Software\Microsoft\Windows\CurrentVersion\Run"""

        const val APPROVED: String = """Software\Microsoft\Windows\CurrentVersion\Explorer\StartupApproved\Run"""
    }
}
