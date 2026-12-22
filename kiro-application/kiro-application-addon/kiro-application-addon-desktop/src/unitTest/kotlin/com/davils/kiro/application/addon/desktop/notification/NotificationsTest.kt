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

package com.davils.kiro.application.addon.desktop.notification

import com.davils.kiro.application.addon.desktop.Limits
import com.davils.kiro.application.addon.desktop.fixture.notificationTest
import com.davils.kiro.translation.core.message.Message
import com.davils.kiro.ui.components.menubar.DesktopPlatform
import com.davils.kiro.ui.window.notification.NotificationIdentity
import com.davils.kiro.ui.window.notification.NotificationObstacle
import com.davils.kiro.ui.window.notification.NotificationPermission
import com.davils.kiro.ui.window.notification.NotificationSignal
import com.davils.kiro.ui.window.notification.NotificationUrgency
import com.davils.kiro.ui.window.testing.NotificationHostMock
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.outcome.failureOrNull
import com.davils.kore.core.outcome.getOrNull
import io.kotest.assertions.nondeterministic.eventually
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import java.util.concurrent.CopyOnWriteArrayList
import kotlin.time.Duration.Companion.seconds

private const val TITLE: String = "Done"

private const val SECRET: String = "s3cr3t"

private const val EXPORT: String = "export"

private const val EARLIER: String = "yesterday"

private const val OPEN: String = "open"

private fun export(calls: MutableList<String>): Notification = notification(TITLE) {
    message(SECRET)
    tag = EXPORT
    urgency = NotificationUrgency.Critical
    isSilent = true
    action(id = OPEN, label = "Open") { calls += OPEN }
    onActivate { calls += "activated" }
}

class NotificationsTest : FunSpec({
    context("a notification") {
        test("goes to the system under the id and the name of the application") {
            notificationTest(
                describe = {
                    applicationId = "com.acme.studio"
                    name = "Studio"
                },
            ) {
                val sent = checkNotNull(notifications.send(export(mutableListOf())).getOrNull())

                sent.route shouldBe NotificationRoute.System
                "$sent" shouldBe "SentNotification(System)"
                host.identity shouldBe NotificationIdentity(applicationId = "com.acme.studio", name = "Studio")
                val spec = host.shown.single()
                spec.id shouldBe EXPORT
                spec.title shouldBe TITLE
                spec.message shouldBe SECRET
                spec.urgency shouldBe NotificationUrgency.Critical
                spec.isSilent shouldBe true
                spec.buttons.map { button -> button.id to button.label } shouldBe listOf(OPEN to "Open")
                val availability = notifications.availability.value
                availability.capabilities shouldBe host.capabilities
                availability.hashCode() shouldNotBe NotificationRoute.System.hashCode()
                logger.records.none { record -> SECRET in "$record" } shouldBe true
            }
        }

        test("without a tag is one of its own") {
            notificationTest {
                repeat(2) { notifications.send(notification(TITLE)).isSuccess shouldBe true }
                val ids = host.shown.map { spec -> spec.id }
                ids.toSet().size shouldBe 2
            }
        }

        test("is taken back once, and not when another took its place") {
            notificationTest {
                val first = checkNotNull(notifications.send(export(mutableListOf())).getOrNull())
                val second = checkNotNull(notifications.send(export(mutableListOf())).getOrNull())
                first.withdraw()
                host.withdrawn shouldBe emptyList()
                second.withdraw()
                second.withdraw()
                host.withdrawn shouldBe listOf(EXPORT)
            }
        }

        test("with actions is taken back when the application ends") {
            val host = NotificationHostMock()
            notificationTest(host = host) {
                notifications.send(export(mutableListOf())).isSuccess shouldBe true
                notifications.send(notification(TITLE)).isSuccess shouldBe true
            }
            host.withdrawn shouldBe listOf(EXPORT)
            host.isClosed shouldBe true
        }
    }

    context("what a person does with a notification") {
        test("runs its action or its click in the application") {
            notificationTest {
                val calls = CopyOnWriteArrayList<String>()
                show()
                repeat(2) { notifications.send(export(calls)).isSuccess shouldBe true }
                host.emit(NotificationSignal.Pressed(id = EXPORT, button = OPEN))
                session.carryOut()
                notifications.send(export(calls)).isSuccess shouldBe true
                host.emit(NotificationSignal.Activated(EXPORT))
                session.carryOut()
                calls shouldBe listOf(OPEN, "activated")
            }
        }

        test("shows the window when nobody remembers the notification") {
            notificationTest {
                show()
                host.emit(NotificationSignal.Activated(EARLIER))
                host.emit(NotificationSignal.Pressed(id = EARLIER, button = OPEN))
                host.emit(NotificationSignal.Closed(EARLIER))
                session.carryOut()
                session.calls shouldBe listOf("launch", "launch", "show", "show")
            }
        }

        test("waits until the application shows itself, up to a limit") {
            notificationTest {
                repeat(Limits.MAX_WAITING_CLICKS + 1) { host.emit(NotificationSignal.Activated("early")) }
                session.calls shouldBe emptyList()
                show()
                session.calls.size shouldBe Limits.MAX_WAITING_CLICKS
                hide()
                host.emit(NotificationSignal.Activated("late"))
                session.calls.size shouldBe Limits.MAX_WAITING_CLICKS
            }
        }
    }

    context("the permission") {
        test("is asked for with the first notification") {
            notificationTest(host = NotificationHostMock(permission = NotificationPermission.Undecided)) {
                notifications.send(notification(TITLE)).isSuccess shouldBe true
                notifications.availability.value.permission shouldBe NotificationPermission.Granted
            }
        }

        test("is asked for when the application starts") {
            val host = NotificationHostMock(
                permission = NotificationPermission.Undecided,
                answer = NotificationPermission.Denied,
            )
            notificationTest(host = host, describe = { permission = PermissionRequest.OnStart }) {
                eventually(5.seconds) { host.permission shouldBe NotificationPermission.Denied }
                notifications.send(notification(TITLE)).failureOrNull() shouldBe NotificationRefusal.NoPermission
            }
        }

        test("is asked for by the application alone when it says so") {
            val host = NotificationHostMock(permission = NotificationPermission.Undecided)
            notificationTest(host = host, describe = { permission = PermissionRequest.ByApplication }) {
                notifications.send(notification(TITLE)).failureOrNull() shouldBe NotificationRefusal.NoPermission
                notifications.requestPermission() shouldBe NotificationPermission.Granted
                notifications.send(notification(TITLE)).isSuccess shouldBe true
            }
        }
    }

    context("a notification that cannot be sent") {
        test("goes to the tray where the system has none, and says why") {
            notificationTest(host = NotificationHostMock(obstacle = NotificationObstacle.NoBundle), hasTray = true) {
                val sent = checkNotNull(notifications.send(notification(TITLE)).getOrNull())
                sent.route shouldBe NotificationRoute.Tray
                sent.withdraw()
                val availability = notifications.availability.value
                availability.obstacle shouldBe NotificationObstacle.NoBundle
                availability.route shouldBe NotificationRoute.Tray
                availability.capabilities.hasButtons shouldBe false
                notifications.requestPermission() shouldBe NotificationPermission.Granted
                "$availability" shouldBe "NotificationAvailability(route=Tray, permission=Granted)"
                val warnings = logger.records.filter { record -> "cannot be used" in record.message }
                warnings.size shouldBe 1
            }
        }

        test("goes to the tray without the service, except on Linux, whose tray needs it as well") {
            val route = NotificationRoute.None.takeIf { DesktopPlatform.current() == DesktopPlatform.Linux }
            notificationTest(host = NotificationHostMock(obstacle = NotificationObstacle.NoService), hasTray = true) {
                notifications.send(notification(TITLE)).isSuccess shouldBe (route == null)
                notifications.availability.value.route shouldBe (route ?: NotificationRoute.Tray)
            }
        }

        test("is refused without a tray") {
            notificationTest(host = NotificationHostMock(obstacle = NotificationObstacle.NoService)) {
                notifications.send(notification(TITLE)).failureOrNull() shouldBe NotificationRefusal.Unavailable
            }
        }

        test("is refused when the system does not take it or there are too many") {
            notificationTest(describe = { maximumPerMinute = 2 }) {
                host.isTaking = false
                notifications.send(notification(TITLE)).failureOrNull() shouldBe NotificationRefusal.Failed
                host.isTaking = true
                notifications.send(notification(TITLE)).isSuccess shouldBe true
                notifications.send(notification(TITLE)).failureOrNull() shouldBe NotificationRefusal.TooMany
            }
        }

        test("is refused when a translation is empty or too long") {
            notificationTest {
                val empty = Message.translated(id = "a.b", arguments = emptyList()) { "" }
                val long = Message.translated(id = "a.c", arguments = emptyList()) {
                    "a".repeat(Limits.MAX_MESSAGE_LENGTH + 1)
                }
                notifications.send(notification(empty)).failureOrNull() shouldBe NotificationRefusal.InvalidText
                notifications.send(notification(TITLE) { message(long) }).failureOrNull() shouldBe
                    NotificationRefusal.InvalidText
            }
        }
    }

    context("an event") {
        test("is equal by what it says") {
            NotificationEvent.Sent(NotificationRoute.System) shouldBe NotificationEvent.Sent(NotificationRoute.System)
            NotificationEvent.Clicked(null) shouldNotBe NotificationEvent.Clicked(OPEN)
            val refused = NotificationEvent.Refused(NotificationRefusal.TooMany)
            refused.hashCode() shouldBe NotificationEvent.Refused(NotificationRefusal.TooMany).hashCode()
            "$refused" shouldBe "Refused(TooMany)"
        }
    }
})
