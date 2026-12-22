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

package com.davils.kiro.ui.window.tray.linux.internal

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import com.davils.kiro.ui.components.menubar.DesktopPlatform
import com.davils.kiro.ui.window.fixture.RecordingApplication
import com.davils.kiro.ui.window.notification.NotificationUrgency
import com.davils.kiro.ui.window.testing.NotificationHostMock
import com.davils.kiro.ui.window.tray.LocalTrayHost
import com.davils.kiro.ui.window.tray.NativeTrayHost
import com.davils.kiro.ui.window.tray.Tray
import com.davils.kiro.ui.window.tray.TrayIcon
import com.davils.kiro.ui.window.tray.TrayNotification
import com.davils.kiro.ui.window.tray.TrayNotificationType
import com.davils.kiro.ui.window.tray.TrayState
import com.davils.kiro.ui.window.tray.trayHostOf
import com.davils.kore.core.annotation.DavilsInternal
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlin.time.Duration.Companion.milliseconds

private const val WAIT: Long = 10_000L

private const val SMALL: Int = 16

private val Wide: Painter = object : Painter() {
    override val intrinsicSize: Size = Size(width = 32f, height = 16f)

    override fun DrawScope.onDraw() {
        drawRect(color = Color.Red, topLeft = Offset.Zero, size = size)
    }
}

private val failed: TrayNotification =
    TrayNotification(title = "Done", message = "All", type = TrayNotificationType.Error)

private fun colorsOf(painter: Painter): List<Int> {
    val pixmap = TrayPixmaps.of(painter).first { found -> found.size == SMALL }
    return listOf(0, SMALL / 2).map { row -> pixmap.colorAt(x = SMALL / 2, y = row) }
}

@OptIn(ExperimentalTestApi::class)
class StatusNotifierHostTest : FunSpec({
    context("the tray of a system") {
        test("is a status notifier on Linux and the one of the JDK elsewhere") {
            trayHostOf(DesktopPlatform.Linux).shouldBeInstanceOf<StatusNotifierHost>()
            trayHostOf(DesktopPlatform.MacOs) shouldBe NativeTrayHost
            trayHostOf(DesktopPlatform.Windows) shouldBe NativeTrayHost
        }
    }

    context("a tray on Linux") {
        test("shows, follows its tooltip, sends its notifications and leaves") {
            linux { shell, scope ->
                val service = NotificationHostMock()
                val host = StatusNotifierHost(hosts = service) {
                    StatusNotifierTray(environment = shell.bus.environment, grace = 20.milliseconds)
                }
                val state = TrayState(id = "com.davils.kiro")
                var tooltip by mutableStateOf("One")
                var isThere by mutableStateOf(true)
                shell.bus.start(scope)
                runComposeUiTest {
                    setContent {
                        CompositionLocalProvider(LocalTrayHost provides host) {
                            with(RecordingApplication()) {
                                if (isThere) {
                                    Tray(icon = TrayIcon(Wide), tooltip = tooltip, menu = {}, state = state)
                                }
                            }
                        }
                    }
                    waitUntil(timeoutMillis = WAIT) { state.isShown == true }
                    tooltip = "Two"
                    state.sendNotification(failed)
                    waitUntil(timeoutMillis = WAIT) { shell.bus.signals.any { found -> found.member == "NewToolTip" } }
                    waitUntil(timeoutMillis = WAIT) { service.shown.size == 1 }
                    isThere = false
                    waitUntil(timeoutMillis = WAIT) { service.isClosed }
                }

                service.shown.single().urgency shouldBe NotificationUrgency.Critical
            }
        }
    }

    context("the image of an icon") {
        test("fills its square, or lies in its middle when it is wide") {
            val red = -65_536

            colorsOf(ColorPainter(Color.Red)) shouldBe listOf(red, red)
            colorsOf(Wide) shouldBe listOf(0, red)
        }
    }
})

private suspend fun linux(
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
    test: suspend (FakeShell, CoroutineScope) -> Unit,
) {
    val scope = CoroutineScope(SupervisorJob() + dispatcher)
    FakeShell().use { shell -> test(shell, scope) }
    scope.cancel()
}
