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

package com.davils.kiro.platform.web.drive.internal

import com.davils.kiro.platform.foreign.Foreign
import com.davils.kiro.platform.foreign.NativeLibrary
import com.davils.kiro.platform.foreign.windows.ChromiumLibrary
import com.davils.kiro.platform.web.drive.internal.linux.GtkOpener
import com.davils.kiro.platform.web.drive.internal.linux.HelperMemory
import com.davils.kiro.platform.web.drive.internal.macos.WebKitOpener
import com.davils.kiro.platform.web.drive.internal.windows.ChromiumOpener
import com.davils.kiro.platform.web.engine.WebCapabilities
import com.davils.kiro.platform.web.engine.WebEngine
import com.davils.kiro.platform.web.page.WebFailure
import com.davils.kiro.platform.web.page.WebFailureReason
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.outcome.Outcome
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import java.awt.GraphicsEnvironment

internal object DesktopEngines {
    private const val MAC: String = "WebKit"
    private const val LINUX: String = "WebKitGTK"
    private const val WINDOWS: String = "WebView2"
    private val names: Map<String, String> = mapOf("Mac" to MAC, "Linux" to LINUX, "Windows" to WINDOWS)

    fun current(
        system: String = System.getProperty("os.name"),
        isNativeAllowed: Boolean = Foreign.isAllowed,
        isHeadless: Boolean = GraphicsEnvironment.isHeadless(),
        dispatcher: CoroutineDispatcher = Dispatchers.IO,
    ): WebEngine {
        val name = nameOf(system)
        val isHere = name == nameOf(System.getProperty("os.name"))
        val opener = name?.takeIf { isHere && isNativeAllowed && !isHeadless }?.let(::openerOf)
        val reason = WebFailureReason.EngineMissing.takeIf { isNativeAllowed } ?: WebFailureReason.NativeAccessDenied
        if (opener == null) return missing(dispatcher = dispatcher, reason = reason)
        val capabilities = WebCapabilities(isAvailable = true, engine = name, isLayered = name != WINDOWS)
        return DrivenEngine(
            capabilities = capabilities,
            dispatcher = dispatcher,
            isNamingFrames = name == WINDOWS,
            opener = KnownOpener(opener),
        )
    }

    private fun nameOf(system: String): String? =
        names.entries.firstOrNull { [start, _] -> system.startsWith(start) }?.value

    private fun openerOf(name: String): DriverOpener? {
        val openers: Map<String, () -> DriverOpener?> = mapOf(
            MAC to { WebKitOpener.takeIf { NativeLibrary.isPresent } },
            LINUX to { GtkOpener.takeIf { HelperMemory.isPresent } },
            WINDOWS to { ChromiumOpener.takeIf { ChromiumLibrary.isPresent } },
        )
        return openers.getValue(name)()
    }

    private fun missing(dispatcher: CoroutineDispatcher, reason: WebFailureReason): WebEngine =
        DrivenEngine(capabilities = WebCapabilities(), dispatcher = dispatcher, missing = reason) {
            Outcome.Failure(WebFailure(reason))
        }
}
