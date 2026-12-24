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

package com.davils.kiro.platform.audio.session.internal.linux

internal object MprisDescription {
    private const val HEADER: String =
        """<!DOCTYPE node PUBLIC "-//freedesktop//DTD D-BUS Object Introspection 1.0//EN" """ +
            """"http://www.freedesktop.org/standards/dbus/1.0/introspect.dtd">"""

    private val calls: Map<String, Map<String, List<String>>> = mapOf(
        Mpris.ROOT to mapOf("Raise" to emptyList(), "Quit" to emptyList()),
        Mpris.PLAYER to mapOf(
            "Next" to emptyList(),
            "Previous" to emptyList(),
            "Pause" to emptyList(),
            "PlayPause" to emptyList(),
            "Stop" to emptyList(),
            "Play" to emptyList(),
            "Seek" to listOf("x"),
            "SetPosition" to listOf("o", "x"),
            "OpenUri" to listOf("s"),
        ),
    )

    private val signals: Map<String, String> = mapOf(
        Mpris.PLAYER to """<signal name="Seeked"><arg type="x"/></signal>""",
    )

    fun of(properties: MprisProperties): String {
        val interfaces = calls.map { [name, methods] ->
            val values = properties.of(name).orEmpty()
            val readable = values.map { [property, value] ->
                """<property name="$property" type="${value.signature}" access="read"/>"""
            }
            val callable = methods.map { [method, types] ->
                val arguments = types.map { type -> """<arg type="$type" direction="in"/>""" }
                """<method name="$method">${joined(arguments)}</method>"""
            }
            """<interface name="$name">${joined(callable + readable)}${signals[name].orEmpty()}</interface>"""
        }
        return "$HEADER<node>${joined(interfaces)}</node>"
    }

    private fun joined(parts: List<String>): String = parts.joinToString(separator = "")
}
