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

package com.davils.kiro.application.addon.desktop.fixture

import com.davils.kaddon.core.addon.createAddon
import com.davils.kaddon.testing.RecordingLogger
import com.davils.kiro.application.addon.desktop.Desktop
import com.davils.kiro.application.addon.desktop.internal.NotificationCenter
import com.davils.kiro.application.addon.desktop.notification.Notifications
import com.davils.kiro.application.addon.desktop.notification.NotificationsBuilder
import com.davils.kiro.application.addon.navigation.Navigation
import com.davils.kiro.application.core.Application
import com.davils.kiro.application.core.logging.ApplicationLoggings
import com.davils.kiro.application.testing.testApplication
import com.davils.kiro.ui.window.testing.NotificationHostMock
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.outcome.failureOrNull
import io.kotest.matchers.shouldBe

@OptIn(DavilsInternal::class)
internal class NotificationStage(
    val application: Application,
    val notifications: Notifications,
    val host: NotificationHostMock,
    val logger: RecordingLogger,
) {
    val session: RecordingSession = RecordingSession(application)

    fun show() {
        (notifications as NotificationCenter).attach(session)
    }

    fun hide() {
        (notifications as NotificationCenter).detach(session)
    }
}

@OptIn(DavilsInternal::class)
internal suspend fun notificationTest(
    host: NotificationHostMock = NotificationHostMock(),
    hasTray: Boolean = false,
    describe: NotificationsBuilder.() -> Unit = {},
    test: suspend NotificationStage.() -> Unit,
) {
    scoped { scope ->
        val logging = RecordingLogging()
        val logAddon = createAddon(id = "com.acme.logging") {
            extend(ApplicationLoggings, logging)
            start { logging }
        }
        val application = testApplication(scope) {
            kaddon {
                install(logAddon)
                install(Navigation) {
                    windows(Main)
                    destinations(Home)
                    ui {}
                }
                install(Desktop) {
                    if (hasTray) tray { icon { mark } }
                    notifications {
                        hosts = host
                        describe()
                    }
                }
            }
        }
        application.start().failureOrNull() shouldBe null
        val shell = checkNotNull(application.host.addons.find(Desktop))
        val stage = NotificationStage(
            application = application,
            notifications = shell.notifications,
            host = host,
            logger = logging.logger,
        )
        stage.test()
        val _ = application.stop()
    }
}
