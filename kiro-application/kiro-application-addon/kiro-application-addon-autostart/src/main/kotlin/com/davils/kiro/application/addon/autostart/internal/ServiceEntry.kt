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
import com.davils.kiro.platform.foreign.macos.LoginItemStatus
import com.davils.kiro.platform.foreign.macos.LoginItems
import com.davils.kore.core.annotation.DavilsInternal
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

private val StatusReadings: Map<LoginItemStatus, Reading> = mapOf(
    LoginItemStatus.NotRegistered to Reading.Absent,
    LoginItemStatus.NotFound to Reading.Absent,
    LoginItemStatus.Enabled to Reading.Ours,
    LoginItemStatus.RequiresApproval to Reading.AwaitingApproval,
)

internal class ServiceEntry(
    private val items: LoginItems,
    override val launcher: String,
    private val dispatcher: CoroutineDispatcher,
) : Entry {
    override suspend fun read(): Reading = withContext(dispatcher) { readingOf(items.status()) }

    override suspend fun write(): Reading = withContext(dispatcher) {
        val isRegistered = items.register()
        val after = readingOf(items.status())
        after.takeIf { isRegistered || after == Reading.AwaitingApproval } ?: FAILED
    }

    override suspend fun remove(): Reading = withContext(dispatcher) {
        val isRemoved = items.unregister()
        val after = readingOf(items.status())
        after.takeIf { isRemoved && after == Reading.Absent } ?: FAILED
    }

    override fun toString(): String = "ServiceEntry"

    private fun readingOf(status: LoginItemStatus?): Reading = status?.let(StatusReadings::get) ?: FAILED

    private companion object {
        val FAILED: Reading = Reading.Failed(AutostartFailure.ServiceManagement)
    }
}
