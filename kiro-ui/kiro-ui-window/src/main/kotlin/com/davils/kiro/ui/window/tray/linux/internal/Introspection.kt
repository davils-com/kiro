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

package com.davils.kiro.ui.window.tray.linux.internal

private const val HEADER: String =
    """<!DOCTYPE node PUBLIC "-//freedesktop//DTD D-BUS Object Introspection 1.0//EN" """ +
        """"http://www.freedesktop.org/standards/dbus/1.0/introspect.dtd">"""

private const val IN: String = "in"

private const val OUT: String = "out"

private const val PIXMAPS: String = "a(iiay)"

internal object Introspection {
    private val item: String = describe(
        name = BusNames.ITEM,
        properties = mapOf(
            "Category" to "s",
            "Id" to "s",
            "Title" to "s",
            "Status" to "s",
            "WindowId" to "i",
            "IconThemePath" to "s",
            "IconName" to "s",
            "IconPixmap" to PIXMAPS,
            "OverlayIconName" to "s",
            "OverlayIconPixmap" to PIXMAPS,
            "AttentionIconName" to "s",
            "AttentionIconPixmap" to PIXMAPS,
            "AttentionMovieName" to "s",
            "ToolTip" to "(sa(iiay)ss)",
            "ItemIsMenu" to "b",
            "Menu" to "o",
        ),
        methods = mapOf(
            "ContextMenu" to listOf("i" to IN, "i" to IN),
            "Activate" to listOf("i" to IN, "i" to IN),
            "SecondaryActivate" to listOf("i" to IN, "i" to IN),
            "Scroll" to listOf("i" to IN, "s" to IN),
            "ProvideXdgActivationToken" to listOf("s" to IN),
        ),
        signals = mapOf(
            "NewTitle" to emptyList(),
            "NewIcon" to emptyList(),
            "NewToolTip" to emptyList(),
            "NewMenu" to emptyList(),
        ),
    )

    private val menu: String = describe(
        name = BusNames.MENU,
        properties = mapOf("Version" to "u", "TextDirection" to "s", "Status" to "s", "IconThemePath" to "as"),
        methods = mapOf(
            "GetLayout" to listOf("i" to IN, "i" to IN, "as" to IN, "u" to OUT, "(ia{sv}av)" to OUT),
            "GetGroupProperties" to listOf("ai" to IN, "as" to IN, "a(ia{sv})" to OUT),
            "GetProperty" to listOf("i" to IN, "s" to IN, "v" to OUT),
            "Event" to listOf("i" to IN, "s" to IN, "v" to IN, "u" to IN),
            "EventGroup" to listOf("a(isvu)" to IN, "ai" to OUT),
            "AboutToShow" to listOf("i" to IN, "b" to OUT),
            "AboutToShowGroup" to listOf("ai" to IN, "ai" to OUT, "ai" to OUT),
        ),
        signals = mapOf(
            "ItemsPropertiesUpdated" to listOf("a(ia{sv})", "a(ias)"),
            "LayoutUpdated" to listOf("u", "i"),
        ),
    )

    fun of(path: String?): String {
        val known = mapOf(BusNames.ITEM_PATH to item, BusNames.MENU_PATH to menu)
        val names = known.keys.map { child -> child.drop(1) }
        val children = names.map { child -> """<node name="$child"/>""" }
        val nodes = joined(children).takeIf { path == "/" }
        return "$HEADER<node>${known[path].orEmpty()}${nodes.orEmpty()}</node>"
    }

    private fun describe(
        name: String,
        properties: Map<String, String>,
        methods: Map<String, List<Pair<String, String>>>,
        signals: Map<String, List<String>>,
    ): String {
        val values = properties.map { [member, type] ->
            """<property name="$member" type="$type" access="read"/>"""
        }
        val calls = methods.map { [member, arguments] ->
            val types = arguments.map { [type, direction] -> """<arg type="$type" direction="$direction"/>""" }
            """<method name="$member">${joined(types)}</method>"""
        }
        val events = signals.map { [member, types] ->
            val arguments = types.map { type -> """<arg type="$type"/>""" }
            """<signal name="$member">${joined(arguments)}</signal>"""
        }
        return """<interface name="$name">${joined(values + calls + events)}</interface>"""
    }

    private fun joined(parts: List<String>): String = parts.joinToString(separator = "")
}
