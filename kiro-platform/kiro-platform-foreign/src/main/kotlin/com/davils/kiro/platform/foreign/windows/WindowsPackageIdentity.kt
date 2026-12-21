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

import com.davils.kiro.platform.foreign.Foreign
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.annotation.DavilsPlatformBinding
import com.davils.kore.core.failure.isolated
import java.lang.foreign.Arena
import java.lang.foreign.MemorySegment
import java.lang.foreign.SymbolLookup
import java.lang.foreign.ValueLayout

private const val INSUFFICIENT_BUFFER: Int = 122

private const val NO_PACKAGE: Int = 15_700

private val Answers: Map<Int, Boolean> = mapOf(INSUFFICIENT_BUFFER to true, NO_PACKAGE to false)

/**
 * [PackageIdentity] through `GetCurrentPackageFullName` of `kernel32.dll`, which answers `ERROR_INSUFFICIENT_BUFFER`
 * to an empty buffer when the process has a package identity and `APPMODEL_ERROR_NO_PACKAGE` when it has none.
 *
 * @param isNativeAllowed whether native code may run, [Foreign.isAllowed] unless a test of the real system says so.
 * @constructor Binds the function; nothing is loaded before the first call.
 * @since 1.0.0
 */
@DavilsInternal
@DavilsPlatformBinding
public class WindowsPackageIdentity(private val isNativeAllowed: Boolean = Foreign.isAllowed) : PackageIdentity {
    private val kernel: SymbolLookup by lazy { Foreign.library("kernel32.dll") }

    override fun isPackaged(): Boolean? {
        if (!isNativeAllowed) return null
        val status = isolated {
            Arena.ofConfined().use { arena ->
                val length = arena.allocate(ValueLayout.JAVA_INT)
                length.set(ValueLayout.JAVA_INT, 0, 0)
                val function = kernel.find("GetCurrentPackageFullName").orElseThrow()
                Foreign.integer(function, listOf(length, MemorySegment.NULL))
            }
        }
        return Answers[status.getOrNull()]
    }

    /**
     * Names the binding only.
     *
     * @return the binding as text.
     * @since 1.0.0
     */
    override fun toString(): String = "WindowsPackageIdentity"
}
