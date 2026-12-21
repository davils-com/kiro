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

package com.davils.kiro.platform.foreign.macos

import com.davils.kiro.platform.foreign.SystemLocale
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.failure.isolated
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CopyOnWriteArrayList

/**
 * A [MacosSystem] for tests that records what was asked and lets a test send what macOS would.
 *
 * @constructor Creates the system; it allows everything until [isRefusing] is set.
 * @since 1.0.0
 */
@DavilsInternal
public class FakeMacosSystem : MacosSystem {
    private val powerListeners: MutableSet<PowerListener> = ConcurrentHashMap.newKeySet()
    private val held: MutableMap<Any, Pair<SleepAssertion, String>> = ConcurrentHashMap()
    private val observers: MutableMap<Any, Triple<NotificationCenter, String, () -> Unit>> = ConcurrentHashMap()
    private val answered: MutableList<Pair<Long, Boolean>> = CopyOnWriteArrayList()
    private val networks: MutableSet<(NetworkPath) -> Unit> = ConcurrentHashMap.newKeySet()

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
     * How many listeners follow the network now.
     *
     * @since 1.0.0
     */
    public val networkFollowers: Int get() = networks.size

    /**
     * Whether every function fails, as when macOS refuses or native access is not allowed.
     *
     * @since 1.0.0
     */
    @Volatile
    public var isRefusing: Boolean = false

    /**
     * The assertions that are held now, with their reason.
     *
     * @since 1.0.0
     */
    public val assertions: List<Pair<SleepAssertion, String>> get() = held.values.toList()

    /**
     * The answers to the power management, the number of the message and whether it was allowed.
     *
     * @since 1.0.0
     */
    public val answers: List<Pair<Long, Boolean>> get() = answered.toList()

    /**
     * How many listeners follow the power management now.
     *
     * @since 1.0.0
     */
    public val powerFollowers: Int get() = powerListeners.size

    /**
     * The notifications that are observed now, by their center.
     *
     * @since 1.0.0
     */
    public val observed: List<Pair<NotificationCenter, String>> get() =
        observers.values.map { [center, name, _] -> center to name }

    /**
     * Tells every listener of the power management a message, contained; one that throws allows it at once.
     *
     * @param message the message.
     * @param notification the number an answer names.
     * @since 1.0.0
     */
    public fun emit(message: PowerMessage, notification: Long) {
        powerListeners.forEach { listener ->
            val told = isolated { listener.told(message, notification) }
            if (told.isFailure && message.isAnswered) answered += notification to true
        }
    }

    /**
     * Posts a notification to every observer of its name in a center, contained.
     *
     * @param center the center.
     * @param name the name of the notification.
     * @since 1.0.0
     */
    public fun post(center: NotificationCenter, name: String) {
        observers.values
            .filter { [observedCenter, observedName, _] -> observedCenter == center && observedName == name }
            .forEach { [_, _, listener] -> val _ = isolated { listener() } }
    }

    /**
     * Hands a path to every listener of the network, contained.
     *
     * @param path the path.
     * @since 1.0.0
     */
    public fun emit(path: NetworkPath) {
        networks.forEach { listener -> val _ = isolated { listener(path) } }
    }

    override fun followNetwork(listener: (NetworkPath) -> Unit): AutoCloseable? {
        if (isRefusing) return null
        networks += listener
        return AutoCloseable { networks -= listener }
    }

    override fun timeZone(): String? = zone.takeUnless { isRefusing }

    override fun locale(): SystemLocale? = systemLocale.takeUnless { isRefusing }

    override fun followPower(listener: PowerListener): PowerRegistration? {
        if (isRefusing) return null
        powerListeners += listener
        return object : PowerRegistration {
            override fun allow(notification: Long): Boolean = answer(notification, isAllowed = true)

            override fun cancel(notification: Long): Boolean = answer(notification, isAllowed = false)

            override fun close() {
                powerListeners -= listener
            }

            private fun answer(notification: Long, isAllowed: Boolean): Boolean {
                if (listener !in powerListeners) return false
                answered += notification to isAllowed
                return true
            }
        }
    }

    override fun preventSleep(assertion: SleepAssertion, reason: String): AutoCloseable? {
        MacosSystem.checkReason(reason)
        if (isRefusing) return null
        val key = Any()
        held[key] = assertion to reason
        return AutoCloseable { val _ = held.remove(key) }
    }

    override fun observe(center: NotificationCenter, name: String, listener: () -> Unit): AutoCloseable? {
        MacosSystem.checkReason(name)
        if (isRefusing) return null
        val key = Any()
        observers[key] = Triple(center, name, listener)
        return AutoCloseable { val _ = observers.remove(key) }
    }

    /**
     * Shows the number of listeners, assertions and observers.
     *
     * @return the system as text.
     * @since 1.0.0
     */
    override fun toString(): String =
        "FakeMacosSystem(powerFollowers=$powerFollowers, assertions=${held.size}, observers=${observers.size})"
}
