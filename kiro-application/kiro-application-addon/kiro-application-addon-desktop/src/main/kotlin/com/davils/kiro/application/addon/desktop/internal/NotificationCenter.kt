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

package com.davils.kiro.application.addon.desktop.internal

import com.davils.kaddon.core.addon.AddonContext
import com.davils.kiro.application.addon.desktop.Limits
import com.davils.kiro.application.addon.desktop.notification.Notification
import com.davils.kiro.application.addon.desktop.notification.NotificationAvailability
import com.davils.kiro.application.addon.desktop.notification.NotificationRefusal
import com.davils.kiro.application.addon.desktop.notification.NotificationRoute
import com.davils.kiro.application.addon.desktop.notification.Notifications
import com.davils.kiro.application.addon.desktop.notification.NotificationsConfiguration
import com.davils.kiro.application.addon.desktop.notification.PermissionRequest
import com.davils.kiro.application.addon.desktop.notification.SentNotification
import com.davils.kiro.application.addon.desktop.notification.applicationIdOf
import com.davils.kiro.application.addon.desktop.notification.isText
import com.davils.kiro.application.addon.navigation.ui.DesktopSession
import com.davils.kiro.translation.core.format.Formats
import com.davils.kiro.translation.core.locale.Language
import com.davils.kiro.ui.components.menubar.DesktopPlatform
import com.davils.kiro.ui.window.notification.NotificationButton
import com.davils.kiro.ui.window.notification.NotificationCapabilities
import com.davils.kiro.ui.window.notification.NotificationHost
import com.davils.kiro.ui.window.notification.NotificationIdentity
import com.davils.kiro.ui.window.notification.NotificationObstacle
import com.davils.kiro.ui.window.notification.NotificationPermission
import com.davils.kiro.ui.window.notification.NotificationSpec
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.outcome.Outcome
import com.davils.kore.core.outcome.failureOrNull
import com.davils.kore.core.outcome.getOrNull
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.getAndUpdate
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.util.concurrent.atomic.AtomicLong
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

private val WITHDRAWAL: Duration = 2.seconds
private val ANSWER: Duration = 2.seconds

internal class NotificationCenter(
    private val context: AddonContext,
    private val configuration: NotificationsConfiguration?,
    private val tray: TrayBubbles,
    private val platform: DesktopPlatform = DesktopPlatform.current(),
) : Notifications {
    private val telemetry: NotificationTelemetry = NotificationTelemetry(context)
    private val clicks: NotificationClicks = NotificationClicks(telemetry)
    private val numbers: AtomicLong = AtomicLong()
    private val found: MutableStateFlow<NotificationAvailability> = MutableStateFlow(availabilityOf(NONE))
    private val limit: RateLimit = RateLimit(
        maximum = configuration?.maximumPerMinute ?: Limits.MAX_PER_MINUTE,
        timeSource = context.timeSource,
    )
    private val gate: HostGate = HostGate(grace = WITHDRAWAL)
    private val showing: Mutex = Mutex()
    private val asking: MutableStateFlow<Deferred<NotificationPermission>?> = MutableStateFlow(null)
    private val opening: Deferred<NotificationHost?> = context.scope.async(context.dispatcher) { open() }

    override val availability: StateFlow<NotificationAvailability> = found.asStateFlow()

    fun begin() {
        if (configuration?.permission != PermissionRequest.OnStart) return
        val _ = context.scope.launch(context.dispatcher) { val _ = requestPermission() }
    }

    fun attach(session: DesktopSession) {
        clicks.attach(session)
    }

    fun detach(session: DesktopSession) {
        clicks.detach(session)
    }

    suspend fun close() {
        gate.close()
        val host = opening.await() ?: return
        try {
            val _ = withTimeoutOrNull(WITHDRAWAL) {
                coroutineScope { clicks.actionable().forEach { id -> launch { host.withdraw(id) } } }
            }
        } finally {
            withContext(NonCancellable) { host.close() }
        }
    }

    override suspend fun requestPermission(): NotificationPermission {
        val host = opening.await() ?: return found.value.permission
        return gate.enter(isQuestion = true) { host.requestPermission() }?.also(::seen) ?: found.value.permission
    }

    override suspend fun send(notification: Notification): Outcome<SentNotification, NotificationRefusal> {
        val id = notification.tag ?: "${context.host.instance}-${numbers.incrementAndGet()}"
        val spec = specOf(id = id, notification = notification)
        val outcome = spec?.let { resolved -> delivered(resolved, notification) }
            ?: Outcome.Failure(NotificationRefusal.InvalidText)
        outcome.failureOrNull()?.let(telemetry::refused)
        outcome.getOrNull()?.let { sent -> telemetry.sent(sent.route) }
        return outcome
    }

    override fun toString(): String = "Notifications(${found.value.route})"

    private suspend fun delivered(
        spec: NotificationSpec,
        notification: Notification,
    ): Outcome<SentNotification, NotificationRefusal> {
        val host = opening.await()
        val refusal = refusalOf(host)
        if (refusal != null) return Outcome.Failure(refusal)
        return host?.let { system -> shown(system, spec, notification) } ?: bubbled(spec)
    }

    private suspend fun refusalOf(host: NotificationHost?): NotificationRefusal? {
        val permission = host?.let { system -> permitted(system) } ?: NotificationPermission.Granted
        val isReachable = host != null || routeWith(found.value.obstacle) == NotificationRoute.Tray
        val known = listOf(
            NotificationRefusal.Unavailable to (!gate.isOpen || !isReachable),
            NotificationRefusal.NoPermission to (permission != NotificationPermission.Granted),
        )
        val first = known.firstOrNull { [_, isRefused] -> isRefused }
        return first?.first ?: NotificationRefusal.TooMany.takeUnless { limit.tryTake() }
    }

    private suspend fun permitted(host: NotificationHost): NotificationPermission {
        val now = gate.enter { host.permission() } ?: return found.value.permission
        val isAsking = configuration?.permission == PermissionRequest.OnFirstNotification
        val permission = now.takeUnless { isAsking && now == NotificationPermission.Undecided }
        return (permission ?: asked() ?: now).also(::seen)
    }

    private suspend fun asked(): NotificationPermission? {
        val question = context.scope.async(context = context.dispatcher, start = CoroutineStart.LAZY) {
            requestPermission()
        }
        val open = asking.getAndUpdate { now -> now?.takeIf { asked -> asked.isActive } ?: question }
        val isFirst = open?.isActive != true
        if (!isFirst) question.cancel()
        return question.takeIf { isFirst }?.let { asked -> withTimeoutOrNull(ANSWER) { asked.await() } }
    }

    private suspend fun shown(
        host: NotificationHost,
        spec: NotificationSpec,
        notification: Notification,
    ): Outcome<SentNotification, NotificationRefusal> {
        val isShown = showing.withLock { taken(host, spec, notification) }
            ?: return Outcome.Failure(NotificationRefusal.Unavailable)
        val sent = sent(host, spec.id, notification).takeIf { isShown }
        return sent?.let { found -> Outcome.Success(found) } ?: Outcome.Failure(NotificationRefusal.Failed)
    }

    private suspend fun taken(host: NotificationHost, spec: NotificationSpec, notification: Notification): Boolean? {
        clicks.announce(id = spec.id, notification = notification)
        try {
            return gate.enter { settled(host, spec) }
        } finally {
            clicks.dismiss(spec.id)
        }
    }

    private suspend fun settled(host: NotificationHost, spec: NotificationSpec): Boolean {
        val isShown = host.show(spec)
        clicks.settle(id = spec.id, isShown = isShown)
        return isShown
    }

    private fun sent(host: NotificationHost, id: String, notification: Notification): SentNotification =
        SentNotification(NotificationRoute.System) {
            val isThere = clicks.forget(id = id, notification = notification)
            if (isThere) gate.enter { host.withdraw(id) }
        }

    private fun bubbled(spec: NotificationSpec): Outcome<SentNotification, NotificationRefusal> {
        tray.show(spec)
        return Outcome.Success(SentNotification(NotificationRoute.Tray) {})
    }

    private suspend fun open(): NotificationHost? {
        val described = configuration ?: return unopened()
        val name = context.host.name
        val identity = NotificationIdentity(
            applicationId = described.applicationId ?: applicationIdOf(name),
            name = described.name ?: name,
        )
        val opened = described.hosts.open(identity = identity, scope = context.scope, onSignal = clicks::signal)
        val host = opened.getOrNull()
        val obstacle = opened.failureOrNull()
        val route = NotificationRoute.System.takeIf { host != null } ?: routeWith(obstacle)
        found.value = NotificationAvailability(
            route = route,
            capabilities = host?.capabilities ?: NONE,
            permission = host?.permission() ?: NotificationPermission.Granted,
            obstacle = obstacle,
        )
        if (host != null) telemetry.opened()
        obstacle?.let { reason -> telemetry.blocked(obstacle = reason, route = route) }
        if (host == null) followTray()
        return host
    }

    private fun unopened(): NotificationHost? {
        found.update { now -> availabilityOf(now.capabilities, tray.route) }
        followTray()
        return null
    }

    private fun routeWith(obstacle: NotificationObstacle?): NotificationRoute {
        val isSharingService = platform == DesktopPlatform.Linux && obstacle == NotificationObstacle.NoService
        return tray.route.takeUnless { isSharingService } ?: NotificationRoute.None
    }

    private fun followTray() {
        val _ = context.scope.launch(context.dispatcher) {
            tray.offered.collect { found.update(::onTrayRoute) }
        }
    }

    private fun onTrayRoute(now: NotificationAvailability): NotificationAvailability = NotificationAvailability(
        route = routeWith(now.obstacle),
        capabilities = now.capabilities,
        permission = now.permission,
        obstacle = now.obstacle,
    )

    private fun seen(permission: NotificationPermission) {
        found.update { now ->
            NotificationAvailability(
                route = now.route,
                capabilities = now.capabilities,
                permission = permission,
                obstacle = now.obstacle,
            )
        }
    }

    private fun specOf(id: String, notification: Notification): NotificationSpec? {
        val formats = clicks.session?.run { application.formats.value } ?: Formats(Language.Root)
        val title = notification.title.text(formats)
        val message = notification.message?.text(formats).orEmpty()
        val buttons = notification.actions.map { action ->
            NotificationButton(id = action.id, label = action.label.text(formats))
        }
        val lines = buttons.map(NotificationButton::label) + title
        val isValid = lines.all { line -> isText(line, Limits.MAX_TEXT_LENGTH) }
        if (!isValid || message.length > Limits.MAX_MESSAGE_LENGTH) return null
        return NotificationSpec(
            id = id,
            title = title,
            message = message,
            urgency = notification.urgency,
            isSilent = notification.isSilent,
            buttons = buttons,
        )
    }

    private companion object {
        val NONE: NotificationCapabilities =
            NotificationCapabilities(hasButtons = false, isReplacing = false, isResponsive = false)

        fun availabilityOf(
            capabilities: NotificationCapabilities,
            route: NotificationRoute = NotificationRoute.None,
        ): NotificationAvailability = NotificationAvailability(
            route = route,
            capabilities = capabilities,
            permission = NotificationPermission.Granted,
            obstacle = null,
        )
    }
}
