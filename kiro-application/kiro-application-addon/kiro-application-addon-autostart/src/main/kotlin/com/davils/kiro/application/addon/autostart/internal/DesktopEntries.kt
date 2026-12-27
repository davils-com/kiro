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

package com.davils.kiro.application.addon.autostart.internal

import com.davils.kiro.application.addon.instance.Limits as InstanceLimits

private const val GROUP: String = "[Desktop Entry]"

private const val EXEC: String = "Exec"

private const val HIDDEN: String = "Hidden"

private const val GNOME_ENABLED: String = "X-GNOME-Autostart-enabled"

private const val REPLACED: Char = '\uFFFD'

private val Line: Regex = Regex("""[A-Za-z0-9-]+(\[[A-Za-z0-9_.@-]+])?=.*""")

private val Reserved: Set<Char> =
    setOf(' ', '\t', '\n', '"', '\'', '\\', '>', '<', '~', '|', '&', ';', '$', '*', '?', '#', '(', ')', '`')

private val QuotedEscapes: Set<Char> = setOf('"', '`', '$', '\\')

internal object DesktopEntries {
    fun exec(launcher: String): String? {
        val isAccepted = Launchers.isPosix(launcher) && Launchers.isPrintable(launcher) && '=' !in launcher
        if (!isAccepted) return null
        return "${argumentOf(launcher)} ${argumentOf(InstanceLimits.AUTOSTART_ARGUMENT)}"
    }

    fun render(name: String, launcher: String): String? {
        val command = exec(launcher)
        if (command == null || !Launchers.isPrintable(name)) return null
        return listOf(
            GROUP,
            "Type=Application",
            "Name=${escaped(name)}",
            "$EXEC=${escaped(command)}",
            "$GNOME_ENABLED=true",
            "$HIDDEN=false",
            "",
        ).joinToString("\n")
    }

    fun isTurnedOff(text: String): Boolean {
        val values = valuesOf(text) ?: return false
        val isOff = values[HIDDEN] == "true" || values[GNOME_ENABLED] == "false"
        return isOff && values[EXEC].orEmpty().endsWith(" ${InstanceLimits.AUTOSTART_ARGUMENT}")
    }

    private fun valuesOf(text: String): Map<String, String>? {
        val lines = text.split('\n').filterNot { line -> line.isEmpty() || line.startsWith("#") }
        val pairs = lines.drop(1).map { line -> line.substringBefore('=') to line.substringAfter('=') }
        val values = pairs.toMap()
        val isPlain = lines.none { line -> REPLACED in line || line.any(Char::isISOControl) }
        val isOwn = lines.firstOrNull() == GROUP && lines.drop(1).all(Line::matches)
        return values.takeIf { isPlain && isOwn && values.size == pairs.size }
    }

    private fun argumentOf(text: String): String {
        val percents = text.replace(oldValue = "%", newValue = "%%")
        if (percents.none { character -> character in Reserved }) return percents
        val inner = percents.map { character -> "\\$character".takeIf { character in QuotedEscapes } ?: "$character" }
        return "\"${inner.joinToString("")}\""
    }

    private fun escaped(value: String): String = value.replace(oldValue = "\\", newValue = """\\""")
}
