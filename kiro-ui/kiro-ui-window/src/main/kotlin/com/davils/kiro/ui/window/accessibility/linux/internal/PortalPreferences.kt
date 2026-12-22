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

package com.davils.kiro.ui.window.accessibility.linux.internal

import com.davils.katalog.files.FilePath
import com.davils.kiro.platform.foreign.dbus.DbusAddress
import com.davils.kiro.platform.foreign.dbus.DbusCall
import com.davils.kiro.platform.foreign.dbus.DbusConnection
import com.davils.kiro.platform.foreign.dbus.DbusWriter
import com.davils.kiro.ui.core.accessibility.AccessibilityPreferences
import com.davils.kiro.ui.core.accessibility.Contrast
import com.davils.kiro.ui.core.accessibility.PreferenceSource
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.failure.attempted
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

private const val BUS: String = "org.freedesktop.DBus"

private const val PORTAL: String = "org.freedesktop.portal.Desktop"

private const val PORTAL_PATH: String = "/org/freedesktop/portal/desktop"

private const val SETTINGS: String = "org.freedesktop.portal.Settings"

private const val CHANGED: String = "SettingChanged"

private const val RULE: String = "type='signal',sender='$PORTAL',interface='$SETTINGS',member='$CHANGED'"

private const val APPEARANCE: String = "org.freedesktop.appearance"

private const val GNOME: String = "org.gnome.desktop.interface"

private const val GNOME_ACCESS: String = "org.gnome.desktop.a11y.interface"

private const val CONTRAST: String = "contrast"

private const val REDUCED_MOTION: String = "reduced-motion"

private const val HIGH_CONTRAST: String = "high-contrast"

private const val ANIMATIONS: String = "enable-animations"

private const val TEXT_SCALE: String = "text-scaling-factor"

private const val ATTEMPTS: Int = 5

private val spaces: Map<String, String> = mapOf(
    CONTRAST to APPEARANCE,
    REDUCED_MOTION to APPEARANCE,
    HIGH_CONTRAST to GNOME_ACCESS,
    ANIMATIONS to GNOME,
    TEXT_SCALE to GNOME,
)

private val scales: ClosedFloatingPointRange<Double> = 0.5..3.0

internal class PortalPreferences(
    private val environment: (String) -> String? = { name -> System.getenv(name) },
    private val timeout: Duration = 3.seconds,
    private val pause: Duration = 2.seconds,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO,
) : PreferenceSource {
    override fun watch(): Flow<AccessibilityPreferences?> {
        val found = channelFlow {
            val path = DbusAddress.of(environment)
            if (path == null) send(null)
            path?.let { found -> keep(found, ::send) }
        }
        return found.distinctUntilChanged()
    }

    override fun toString(): String = "PortalPreferences"

    private suspend fun keep(path: FilePath, tell: suspend (AccessibilityPreferences?) -> Unit) {
        var round = 0
        while (round < ATTEMPTS) {
            val connection = DbusConnection.open(path, dispatcher, timeout)
            val isFollowed = connection?.let { opened -> follow(opened, tell) } == true
            if (!isFollowed) tell(null)
            round = (round + 1).takeUnless { isFollowed } ?: 0
            delay(pause * (round + 1))
        }
    }

    private suspend fun follow(
        connection: DbusConnection,
        tell: suspend (AccessibilityPreferences?) -> Unit,
    ): Boolean = coroutineScope {
        val changes = Channel<Unit>(Channel.CONFLATED)
        connection.listen(this, onClosed = { val _ = changes.close() }) { message ->
            if (message.member == CHANGED) {
                val _ = changes.trySend(Unit)
            }
        }
        try {
            val greeted = connection.call(busCall(member = "Hello"))
            val matched = connection.call(busCall(member = "AddMatch", signature = "s") { string(RULE) })
            var found = settingsOf(connection).takeIf { greeted != null && matched != null }
            val isFollowed = found != null
            while (found != null) {
                tell(preferencesOf(found))
                val change = changes.receiveCatching()
                found = change.getOrNull()?.let { _ -> settingsOf(connection) }
            }
            isFollowed
        } finally {
            connection.close()
        }
    }

    private suspend fun settingsOf(connection: DbusConnection): Map<String, Any?>? {
        val found = mutableMapOf<String, Any?>()
        for ([key, space] in spaces) {
            val reply = connection.answer(readCall(space = space, key = key)) ?: return null
            val value = attempted { reply.reader().value() }
            found[key] = value.getOrNull().takeIf { reply.errorName == null }
        }
        return found
    }

    private fun preferencesOf(settings: Map<String, Any?>): AccessibilityPreferences? {
        if (settings.values.all { value -> value == null }) return null
        val isStrong = settings[CONTRAST] == 1 || settings[HIGH_CONTRAST] == true
        val scale = settings[TEXT_SCALE] as? Double
        return AccessibilityPreferences(
            contrast = Contrast.High.takeIf { isStrong } ?: Contrast.Standard,
            isMotionReduced = settings[REDUCED_MOTION] == 1 || settings[ANIMATIONS] == false,
            textScale = scale?.takeIf { value -> value in scales }?.toFloat() ?: 1f,
        )
    }
}

private fun readCall(space: String, key: String): DbusCall = DbusCall(
    destination = PORTAL,
    path = PORTAL_PATH,
    interfaceName = SETTINGS,
    member = "Read",
    signature = "ss",
) {
    string(space)
    string(key)
}

private fun busCall(member: String, signature: String = "", write: DbusWriter.() -> Unit = {}): DbusCall = DbusCall(
    destination = BUS,
    path = "/org/freedesktop/DBus",
    interfaceName = BUS,
    member = member,
    signature = signature,
    write = write,
)
