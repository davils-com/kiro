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

package com.davils.kiro.ui.window.accessibility.windows.internal

import com.davils.kiro.ui.window.notification.foreign.internal.Foreign
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.annotation.DavilsPlatformBinding
import java.lang.foreign.Arena
import java.lang.foreign.MemorySegment
import java.lang.foreign.SymbolLookup
import java.lang.foreign.ValueLayout

private const val CLIENT_AREA_ANIMATION: Int = 0x1042

private const val CURRENT_USER: Int = 0x80000001.toInt()

private const val ANY_NUMBER: Int = 0x18

private const val ACCESSIBILITY: String = "Software\\Microsoft\\Accessibility"

private const val TEXT_SCALE: String = "TextScaleFactor"

@DavilsPlatformBinding
internal object WindowsSettings {
    private val user: SymbolLookup by lazy { Foreign.library("user32.dll") }
    private val advapi: SymbolLookup by lazy { Foreign.library("advapi32.dll") }

    fun isAnimated(): Boolean? = number { target, _ ->
        val function = user.find("SystemParametersInfoW").orElseThrow()
        Foreign.integer(function, listOf(CLIENT_AREA_ANIMATION, 0, target, 0)) != 0
    }?.let { value -> value != 0 }

    fun textPercent(): Int? = number { target, arena ->
        val size = arena.allocateFrom(ValueLayout.JAVA_INT, Int.SIZE_BYTES)
        val arguments = listOf(
            MemorySegment.ofAddress(CURRENT_USER.toLong()),
            arena.allocateFrom(ACCESSIBILITY, Charsets.UTF_16LE),
            arena.allocateFrom(TEXT_SCALE, Charsets.UTF_16LE),
            ANY_NUMBER,
            MemorySegment.NULL,
            target,
            size,
        )
        Foreign.integer(advapi.find("RegGetValueW").orElseThrow(), arguments) == 0
    }

    private fun number(read: (target: MemorySegment, arena: Arena) -> Boolean): Int? {
        if (!Foreign.isAllowed) return null
        return Arena.ofConfined().use { arena ->
            val target = arena.allocate(ValueLayout.JAVA_INT)
            val isRead = read(target, arena)
            target.get(ValueLayout.JAVA_INT, 0).takeIf { isRead }
        }
    }
}
