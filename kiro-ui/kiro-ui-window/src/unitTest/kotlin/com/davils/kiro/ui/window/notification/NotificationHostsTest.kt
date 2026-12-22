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

package com.davils.kiro.ui.window.notification

import com.davils.kiro.ui.components.menubar.DesktopPlatform
import com.davils.kiro.ui.window.testing.NotificationHostMock
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.outcome.Outcome
import com.davils.kore.core.outcome.failureOrNull
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob

private const val EXPORT: String = "export"

private val Identity: NotificationIdentity = NotificationIdentity(applicationId = "com.acme.studio", name = "Studio")

private val Spec: NotificationSpec = NotificationSpec(
    id = EXPORT,
    title = "Done",
    message = "",
    urgency = NotificationUrgency.Normal,
    isSilent = false,
    buttons = emptyList(),
)

class NotificationHostsTest : FunSpec({
    context("the notifications of a system") {
        test("are its own") {
            val hosts = DesktopPlatform.entries.associateWith { platform -> "${NotificationHosts.hostsOf(platform)}" }

            hosts[DesktopPlatform.Linux] shouldBe "FreedesktopNotifications"
            hosts[DesktopPlatform.MacOs] shouldBe "MacosNotifications"
            hosts[DesktopPlatform.Windows] shouldBe "WindowsNotifications"
            NotificationHosts.System shouldNotBe null
        }

        test("are none on a system Kiro does not know") {
            val hosts = NotificationHosts.hostsOf(DesktopPlatform.Other)
            val opened = hosts.open(identity = Identity, scope = CoroutineScope(SupervisorJob()), onSignal = {})
            opened.failureOrNull() shouldBe NotificationObstacle.UnknownSystem
        }
    }

    context("the mock of the notifications") {
        test("records what it is asked and acts as a person") {
            val host = NotificationHostMock(permission = NotificationPermission.Undecided)
            val signals = mutableListOf<NotificationSignal>()

            host.open(Identity, CoroutineScope(SupervisorJob()), signals::add) shouldBe Outcome.Success(host)
            host.identity shouldBe Identity
            host.permission() shouldBe NotificationPermission.Undecided
            host.requestPermission() shouldBe NotificationPermission.Granted
            host.show(Spec) shouldBe true
            host.isTaking = false
            host.show(Spec) shouldBe false
            host.shown shouldBe listOf(Spec)
            host.withdraw(EXPORT)
            host.withdrawn shouldBe listOf(EXPORT)
            host.emit(NotificationSignal.Closed(EXPORT))
            signals shouldBe listOf(NotificationSignal.Closed(EXPORT))
            host.capabilities.hasButtons shouldBe true
            host.close()
            host.isClosed shouldBe true
        }

        test("can be one that is not there") {
            val host = NotificationHostMock(obstacle = NotificationObstacle.NoBundle)
            val opened = host.open(Identity, CoroutineScope(SupervisorJob())) {}
            opened.failureOrNull() shouldBe NotificationObstacle.NoBundle
        }
    }

    context("a signal") {
        test("is equal by what it says and shows no id") {
            val pressed = NotificationSignal.Pressed(id = EXPORT, button = "open")
            val signals = listOf(NotificationSignal.Activated(EXPORT), pressed, NotificationSignal.Closed(EXPORT))
            val same = listOf(
                NotificationSignal.Activated(EXPORT),
                NotificationSignal.Pressed(id = EXPORT, button = "open"),
                NotificationSignal.Closed(EXPORT),
            )

            signals shouldBe same
            signals.map { signal -> signal.hashCode() } shouldBe same.map { signal -> signal.hashCode() }
            signals.map { signal -> "$signal" } shouldBe listOf("Activated", "Pressed", "Closed")
            signals.map { signal -> signal.id }.toSet() shouldBe setOf(EXPORT)
            pressed shouldNotBe NotificationSignal.Pressed(id = EXPORT, button = "other")
        }
    }

    context("the values of a notification") {
        test("are equal by what they hold and show it") {
            val button = NotificationButton(id = "open", label = "Open")
            val asking = Spec.copy(buttons = listOf(button))

            button shouldBe button.copy()
            button.hashCode() shouldBe button.copy().hashCode()
            button shouldNotBe button.copy(label = "Show")
            "$button" shouldBe "NotificationButton(id=open, label=Open)"
            Identity shouldBe Identity.copy()
            Identity.hashCode() shouldBe Identity.copy().hashCode()
            Identity shouldNotBe Identity.copy(name = "Works")
            "$Identity" shouldBe "NotificationIdentity(applicationId=com.acme.studio, name=Studio)"
            asking shouldBe asking.copy()
            asking.hashCode() shouldBe asking.copy().hashCode()
            asking shouldNotBe Spec
            "$asking" shouldBe "NotificationSpec(id=export, title=Done, message=, urgency=Normal, isSilent=false, " +
                "buttons=[$button])"
        }
    }
})
