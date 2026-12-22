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

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import com.davils.kaddon.core.addon.Addon
import com.davils.kaddon.core.addon.Unconfigured
import com.davils.kaddon.core.addon.UnconfiguredBuilder
import com.davils.kaddon.core.addon.createAddon
import com.davils.kaddon.core.extension.Extensions
import com.davils.kiro.application.addon.desktop.TrayEntries
import com.davils.kiro.application.addon.desktop.internal.TrayBubbles
import com.davils.kiro.application.addon.desktop.internal.TrayPart
import com.davils.kiro.application.addon.desktop.internal.TrayPresence
import com.davils.kiro.application.addon.desktop.tray.TrayBuilder
import com.davils.kiro.application.addon.desktop.tray.TrayEntry
import com.davils.kiro.application.core.ApplicationBuilder
import com.davils.kiro.application.core.logging.ApplicationLoggings
import com.davils.kiro.application.testing.testApplication
import com.davils.kiro.ui.window.testing.TrayHostMock
import com.davils.kiro.ui.window.tray.TrayIcon
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.outcome.failureOrNull
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.withContext

internal const val WAIT: Long = 10_000L

internal const val ENTRIES_ID: String = "com.acme.entries"

internal val mark: TrayIcon = TrayIcon(light = ColorPainter(Color.Black))

internal fun entriesAddon(entry: TrayEntry): Addon<UnconfiguredBuilder, Unconfigured, TrayEntry> =
    createAddon(id = ENTRIES_ID) {
        extend(TrayEntries, entry)
        start { entry }
    }

internal suspend fun <T> scoped(
    dispatcher: CoroutineDispatcher = Dispatchers.Default,
    block: suspend (CoroutineScope) -> T,
): T {
    val scope = CoroutineScope(SupervisorJob() + dispatcher)
    try {
        return block(scope)
    } finally {
        scope.cancel()
    }
}

@OptIn(ExperimentalTestApi::class)
internal fun trayUiTest(
    tray: TrayBuilder.() -> Unit,
    isSupported: Boolean = true,
    application: ApplicationBuilder.() -> Unit = {},
    logging: RecordingLogging = RecordingLogging(),
    dispatcher: CoroutineDispatcher = Dispatchers.Default,
    test: suspend ComposeUiTest.(TrayStage) -> Unit,
) {
    runComposeUiTest {
        scoped { scope ->
            var declared: Extensions<TrayEntry>? = null
            val point = createAddon(id = "com.acme.point") {
                declared = declare(TrayEntries)
                start { this@runComposeUiTest }
            }
            val logAddon = createAddon(id = "com.acme.logging") {
                extend(ApplicationLoggings, logging)
                start { logging }
            }
            val described = testApplication(scope) {
                application()
                kaddon {
                    install(point)
                    install(logAddon)
                }
            }
            val started = withContext(dispatcher) { described.start() }
            started.failureOrNull() shouldBe null
            val presence = TrayPresence(TrayBubbles(id = "studio", isDescribed = true))
            val builder = TrayBuilder()
            builder.tray()
            val part = TrayPart(
                tray = builder.build(),
                name = "studio",
                contributions = checkNotNull(declared),
                presence = presence,
            )
            val stage = TrayStage(
                application = described,
                host = TrayHostMock(isSupported = isSupported),
                presence = presence,
                part = part,
            )
            setContent { stage.Show() }
            waitForIdle()
            test(stage)
            val _ = described.stop()
        }
    }
}
