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

package com.davils.kiro.application.addon.desktop.fixture

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import com.davils.kaddon.core.addon.Addon
import com.davils.kaddon.core.addon.AddonId
import com.davils.kaddon.core.addon.Unconfigured
import com.davils.kaddon.core.addon.UnconfiguredBuilder
import com.davils.kiro.application.addon.desktop.internal.DesktopShellImpl
import com.davils.kiro.application.addon.desktop.internal.TrayPart
import com.davils.kiro.application.core.Application
import com.davils.kiro.ui.components.menubar.native.NativeMenuEntry
import com.davils.kiro.ui.core.ApplicationThemeProvider
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.window.testing.TrayHostMock
import com.davils.kiro.ui.window.tray.LocalTrayHost
import com.davils.kiro.ui.window.tray.TraySpec
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.outcome.failureOrNull
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

internal class TrayStage(
    val application: Application,
    val host: TrayHostMock,
    val shell: DesktopShellImpl,
    private val part: TrayPart,
    private val dispatcher: CoroutineDispatcher = Dispatchers.Default,
) {
    val session: RecordingSession = RecordingSession(application)

    val spec: TraySpec get() = host.shown.last()

    val entries: List<NativeMenuEntry> get() = spec.entries

    suspend fun load(addon: Addon<UnconfiguredBuilder, Unconfigured, *>) {
        val loaded = withContext(dispatcher) { application.host.load(addon) }
        loaded.failureOrNull() shouldBe null
    }

    suspend fun unload(id: AddonId) {
        val unloaded = withContext(dispatcher) { application.host.unload(id) }
        unloaded.failureOrNull() shouldBe null
    }

    @Composable
    fun Show() {
        ApplicationThemeProvider(theme = Theme.light()) {
            CompositionLocalProvider(LocalTrayHost provides host) { with(part) { NoExit.Content(session) } }
        }
    }
}
