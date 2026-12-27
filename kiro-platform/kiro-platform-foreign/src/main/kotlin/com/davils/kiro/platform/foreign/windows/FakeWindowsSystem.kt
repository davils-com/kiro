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

package com.davils.kiro.platform.foreign.windows

import com.davils.kiro.platform.foreign.SystemLocale
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.failure.isolated
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CopyOnWriteArrayList

/**
 * A [WindowsSystem] for tests that records what was asked and lets a test send what Windows would.
 *
 * @param hasThreads whether its windows run on threads of their own, as those of Windows do.
 * @constructor Creates the system; it allows everything until [isRefusing] is set.
 * @since 1.0.0
 */
@DavilsInternal
public class FakeWindowsSystem(private val hasThreads: Boolean = false) : WindowsSystem {
    private val opened: MutableList<FakeMessageWindow> = CopyOnWriteArrayList()
    private val requests: MutableList<FakePowerRequest> = CopyOnWriteArrayList()
    private val networks: MutableSet<(NetworkHint) -> Unit> = ConcurrentHashMap.newKeySet()
    private val allowed: MutableList<Int> = CopyOnWriteArrayList()
    private val sessionWindows: MutableSet<MessageWindow> = ConcurrentHashMap.newKeySet()
    private val suspendWindows: MutableSet<MessageWindow> = ConcurrentHashMap.newKeySet()
    private val blocks: MutableMap<MessageWindow, String> = ConcurrentHashMap()

    /**
     * Whether every function fails, as when Windows refuses or native access is not allowed.
     *
     * @since 1.0.0
     */
    @Volatile
    public var isRefusing: Boolean = false

    /**
     * Whether [followNetwork] works, which it does not before Windows 10 version 2004.
     *
     * @since 1.0.0
     */
    @Volatile
    public var isTellingNetwork: Boolean = true

    /**
     * The name of the time zone [timeZone] answers.
     *
     * @since 1.0.0
     */
    @Volatile
    public var zone: String? = "Europe/Berlin"

    /**
     * What [locale] answers.
     *
     * @since 1.0.0
     */
    @Volatile
    public var systemLocale: SystemLocale? = SystemLocale(languages = listOf("en-US"), region = "US")

    /**
     * The windows that were opened.
     *
     * @since 1.0.0
     */
    public val windows: List<FakeMessageWindow> get() = opened.toList()

    /**
     * The power requests that were created.
     *
     * @since 1.0.0
     */
    public val powerRequests: List<FakePowerRequest> get() = requests.toList()

    /**
     * The processes that were allowed to take the foreground.
     *
     * @since 1.0.0
     */
    public val foregrounds: List<Int> get() = allowed.toList()

    /**
     * The windows that follow the sessions now.
     *
     * @since 1.0.0
     */
    public val sessionFollowers: Set<MessageWindow> get() = sessionWindows.toSet()

    /**
     * The windows that follow suspend and resume now.
     *
     * @since 1.0.0
     */
    public val suspendFollowers: Set<MessageWindow> get() = suspendWindows.toSet()

    /**
     * The reasons that block the shutdown now, by their window.
     *
     * @since 1.0.0
     */
    public val shutdownBlocks: Map<MessageWindow, String> get() = blocks.toMap()

    /**
     * How many listeners follow the network now.
     *
     * @since 1.0.0
     */
    public val networkListeners: Int get() = networks.size

    /**
     * Hands a hint to every listener of the network, contained.
     *
     * @param hint the hint.
     * @since 1.0.0
     */
    public fun emit(hint: NetworkHint) {
        networks.forEach { listener -> val _ = isolated { listener(hint) } }
    }

    @Suppress("MissingUseCall")
    override fun window(name: String, scope: WindowScope, handler: MessageHandler): MessageWindow? {
        WindowsSystem.checkReason(name)
        if (isRefusing) return null
        val window = FakeMessageWindow(name = name, scope = scope, handler = handler, hasThread = hasThreads)
        return window.also(opened::add)
    }

    override fun followSessions(window: MessageWindow): AutoCloseable? = followed(window, sessionWindows)

    override fun followSuspend(window: MessageWindow): AutoCloseable? = followed(window, suspendWindows)

    @Suppress("MissingUseCall")
    override fun powerRequest(reason: String): PowerRequest? {
        WindowsSystem.checkReason(reason)
        if (isRefusing) return null
        return FakePowerRequest(reason).also(requests::add)
    }

    override fun blockShutdown(window: MessageWindow, reason: String): AutoCloseable? {
        WindowsSystem.checkReason(reason)
        if (isRefusing || window.scope() != WindowScope.TopLevel || !window.isOpen) return null
        window.onThread { blocks[window] = reason }
        return AutoCloseable { val _ = isolated { window.onThread { blocks.remove(window) } } }
    }

    override fun followNetwork(listener: (NetworkHint) -> Unit): AutoCloseable? {
        if (isRefusing || !isTellingNetwork) return null
        networks += listener
        return AutoCloseable { networks -= listener }
    }

    override fun timeZone(): String? = zone.takeUnless { isRefusing }

    override fun locale(): SystemLocale? = systemLocale.takeUnless { isRefusing }

    override fun allowForeground(processId: Int): Boolean {
        if (isRefusing) return false
        allowed += processId
        return true
    }

    /**
     * Shows the number of windows and requests.
     *
     * @return the system as text.
     * @since 1.0.0
     */
    override fun toString(): String = "FakeWindowsSystem(windows=${opened.size}, powerRequests=${requests.size})"

    private fun followed(window: MessageWindow, followers: MutableSet<MessageWindow>): AutoCloseable? {
        if (isRefusing || !window.isOpen) return null
        followers += window
        return AutoCloseable { followers -= window }
    }

    private fun MessageWindow.scope(): WindowScope? = (this as? FakeMessageWindow)?.scope
}
