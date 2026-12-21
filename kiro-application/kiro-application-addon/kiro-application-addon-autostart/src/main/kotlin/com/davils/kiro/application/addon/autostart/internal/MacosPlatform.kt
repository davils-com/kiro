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

import com.davils.kiro.application.addon.autostart.UnsupportedReason
import com.davils.kiro.platform.foreign.macos.LoginItems
import com.davils.kore.core.annotation.DavilsInternal
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private const val EXTENSION: String = ".plist"

internal class MacosPlatform(
    private val items: LoginItems,
    override val inspection: LauncherInspection,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO,
) : AutostartPlatform {
    override suspend fun entryOf(placement: Placement): Entry {
        val bundle = withContext(dispatcher) { items.bundle() }
        val status = bundle?.let { _ -> withContext(dispatcher) { items.status() } }
        if (bundle != null && status != null) return ServiceEntry(items, bundle, dispatcher)
        return agentOf(placement)
    }

    override fun toString(): String = "MacosPlatform"

    private fun agentOf(placement: Placement): Entry {
        val launcher = placement.launcher
        val reason = UnsupportedReason.NoLauncher.takeIf { launcher == null }
            ?: UnsupportedReason.NoMount.takeUnless { placement.hasMount }
        if (reason != null || launcher == null) return UnsupportedEntry(reason ?: UnsupportedReason.NoLauncher)
        return FileEntry(
            files = placement.files,
            name = "${placement.appId}$EXTENSION",
            launcher = launcher,
            content = PropertyLists.render(label = placement.appId, launcher = launcher),
        )
    }
}
