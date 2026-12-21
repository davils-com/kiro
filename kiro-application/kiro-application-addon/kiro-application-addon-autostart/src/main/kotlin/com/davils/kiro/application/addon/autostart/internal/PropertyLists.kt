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

private const val BUNDLE: String = ".app"

private const val OPEN: String = "/usr/bin/open"

private const val TAB: Char = '\t'

private const val DOCTYPE: String =
    """<!DOCTYPE plist PUBLIC "-//Apple//DTD PLIST 1.0//EN" "http://www.apple.com/DTDs/PropertyList-1.0.dtd">"""

private val Escapes: Map<Char, String> = mapOf(
    '&' to "&amp;",
    '<' to "&lt;",
    '>' to "&gt;",
    '"' to "&quot;",
    '\'' to "&apos;",
)

internal object PropertyLists {
    fun argumentsOf(launcher: String): List<String>? {
        if (!Launchers.isPosix(launcher) || !Launchers.isPrintable(launcher)) return null
        val isBundle = launcher.endsWith(BUNDLE)
        val opened = listOf(OPEN, launcher, "--args", InstanceLimits.AUTOSTART_ARGUMENT)
        return opened.takeIf { isBundle } ?: listOf(launcher, InstanceLimits.AUTOSTART_ARGUMENT)
    }

    fun render(label: String, launcher: String): String? {
        val arguments = argumentsOf(launcher)
        if (arguments == null || !Launchers.isPrintable(label)) return null
        val lines = buildList {
            add("""<?xml version="1.0" encoding="UTF-8"?>""")
            add(DOCTYPE)
            add("""<plist version="1.0">""")
            add("<dict>")
            add("$TAB<key>Label</key>")
            add("$TAB<string>${escaped(label)}</string>")
            add("$TAB<key>ProgramArguments</key>")
            add("$TAB<array>")
            arguments.forEach { argument -> add("$TAB$TAB<string>${escaped(argument)}</string>") }
            add("$TAB</array>")
            add("$TAB<key>RunAtLoad</key>")
            add("$TAB<true/>")
            add("</dict>")
            add("</plist>")
            add("")
        }
        return lines.joinToString("\n")
    }

    private fun escaped(text: String): String =
        text.map { character -> Escapes[character] ?: "$character" }.joinToString("")
}
