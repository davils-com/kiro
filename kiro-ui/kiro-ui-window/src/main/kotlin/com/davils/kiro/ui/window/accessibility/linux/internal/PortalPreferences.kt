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
import kotlinx.coroutines.channels.consumeEach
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

private val scales: ClosedFloatingPointRange<Double> = 0.5..3.0

internal class PortalPreferences(
    private val environment: (String) -> String? = { name -> System.getenv(name) },
    private val timeout: Duration = 3.seconds,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO,
) : PreferenceSource {
    override fun watch(): Flow<AccessibilityPreferences?> {
        val found = channelFlow {
            opened()?.let { connection -> follow(connection).collect(::send) } ?: send(null)
        }
        return found.distinctUntilChanged()
    }

    override fun toString(): String = "PortalPreferences"

    private suspend fun opened(): DbusConnection? {
        val path = DbusAddress.of(environment) ?: return null
        return DbusConnection.open(path, dispatcher, timeout)
    }

    private fun follow(connection: DbusConnection): Flow<AccessibilityPreferences?> = channelFlow {
        val changes = Channel<Unit>(Channel.CONFLATED)
        connection.listen(this) { message ->
            if (message.member == CHANGED) {
                val _ = changes.trySend(Unit)
            }
        }
        try {
            val greeted = connection.call(busCall(member = "Hello"))
            val matched = connection.call(busCall(member = "AddMatch", signature = "s") { string(RULE) })
            val isFollowed = greeted != null && matched != null
            send(preferencesOf(connection).takeIf { isFollowed })
            changes.consumeEach { _ -> send(preferencesOf(connection)) }
        } finally {
            connection.close()
        }
    }

    private suspend fun preferencesOf(connection: DbusConnection): AccessibilityPreferences? {
        val contrast = connection.read(space = APPEARANCE, key = "contrast")
        val motion = connection.read(space = APPEARANCE, key = "reduced-motion")
        val strong = connection.read(space = GNOME_ACCESS, key = "high-contrast")
        val animated = connection.read(space = GNOME, key = "enable-animations")
        val scale = connection.read(space = GNOME, key = "text-scaling-factor")
        val found = listOf(contrast, motion, strong, animated, scale)
        if (found.all { value -> value == null }) return null
        val isStrong = contrast == 1 || strong == true
        return AccessibilityPreferences(
            contrast = Contrast.High.takeIf { isStrong } ?: Contrast.Standard,
            isMotionReduced = motion == 1 || animated == false,
            textScale = (scale as? Double)?.takeIf { value -> value in scales }?.toFloat() ?: 1f,
        )
    }

    private suspend fun DbusConnection.read(space: String, key: String): Any? {
        val call = DbusCall(
            destination = PORTAL,
            path = PORTAL_PATH,
            interfaceName = SETTINGS,
            member = "Read",
            signature = "ss",
        ) {
            string(space)
            string(key)
        }
        val reply = call(call) ?: return null
        val value = attempted { reply.reader().value() }
        return value.getOrNull()
    }
}

private fun busCall(member: String, signature: String = "", write: DbusWriter.() -> Unit = {}): DbusCall = DbusCall(
    destination = BUS,
    path = "/org/freedesktop/DBus",
    interfaceName = BUS,
    member = member,
    signature = signature,
    write = write,
)
