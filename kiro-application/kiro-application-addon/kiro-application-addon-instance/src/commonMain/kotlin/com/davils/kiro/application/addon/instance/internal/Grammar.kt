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

package com.davils.kiro.application.addon.instance.internal

import com.davils.katalog.files.FilePath
import com.davils.kiro.application.addon.instance.InstanceArguments
import com.davils.kiro.application.addon.instance.Limits

private const val DASHES: String = "--"

private const val ASSIGNMENT: Char = '='

private const val PAIR: Int = 2

private val LINK: Regex = Regex("[A-Za-z][A-Za-z0-9+.-]*:.+")

internal class Grammar(private val declared: InstanceArguments) {
    fun split(raw: List<String>): Split {
        val sink = Sink()
        var index = 0
        while (index < raw.size) {
            index += placed(raw = raw, index = index, sink = sink)
        }
        return Split(
            arguments = sink.arguments.toList(),
            files = sink.files.toList(),
            links = sink.links.toList(),
            unknown = sink.unknown.toList(),
            isAutostart = sink.isAutostart,
        )
    }

    fun isDeclared(arguments: List<String>): Boolean {
        var index = 0
        var isDeclared = true
        while (isDeclared && index < arguments.size) {
            val taken = takenAt(arguments = arguments, index = index)
            isDeclared = taken != null
            index += taken ?: 0
        }
        return isDeclared
    }

    private fun placed(raw: List<String>, index: Int, sink: Sink): Int {
        val argument = raw[index]
        val isAutostart = argument == Limits.AUTOSTART_ARGUMENT
        val taken = takenAt(arguments = raw, index = index)
        val count = taken ?: 1
        val target = sink.arguments.takeIf { _ -> taken != null }
            ?: sink.unknown.takeIf { _ -> argument.startsWith(DASHES) }
            ?: sink.files.takeIf { _ -> isAbsolute(argument) }
            ?: sink.links.takeIf { _ -> LINK.matches(argument) }
            ?: sink.unknown
        if (isAutostart) sink.isAutostart = true
        if (!isAutostart) target += raw.subList(fromIndex = index, toIndex = index + count)
        return count
    }

    private fun takenAt(arguments: List<String>, index: Int): Int? {
        val argument = arguments[index]
        val name = argument.substringBefore(ASSIGNMENT)
        val isAssigned = argument.length > name.length
        val isFlag = !isAssigned && argument in declared.flags
        val isAssignment = isAssigned && name in declared.options
        val isPair = !isAssigned && argument in declared.options && index + 1 < arguments.size
        return PAIR.takeIf { _ -> isPair } ?: 1.takeIf { _ -> isFlag || isAssignment }
    }

    private fun isAbsolute(text: String): Boolean = FilePath.parseOrNull(text)?.isAbsolute == true

    private class Sink {
        val arguments: MutableList<String> = mutableListOf()
        val files: MutableList<String> = mutableListOf()
        val links: MutableList<String> = mutableListOf()
        val unknown: MutableList<String> = mutableListOf()
        var isAutostart: Boolean = false
    }
}
