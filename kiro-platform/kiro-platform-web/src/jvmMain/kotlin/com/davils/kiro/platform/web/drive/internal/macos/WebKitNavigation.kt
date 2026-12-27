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

package com.davils.kiro.platform.web.drive.internal.macos

import com.davils.kiro.platform.foreign.macos.ObjectiveC
import com.davils.kiro.platform.web.drive.internal.DriverEvent
import com.davils.kiro.platform.web.drive.internal.DriverHost
import com.davils.kiro.platform.web.drive.internal.NavigationRequest
import com.davils.kiro.platform.web.page.WebFailure
import com.davils.kiro.platform.web.page.WebFailureReason
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.annotation.DavilsPlatformBinding
import java.lang.foreign.MemorySegment

@DavilsPlatformBinding
internal class WebKitNavigation(
    private val host: DriverHost,
    private val view: () -> MemorySegment,
    private val onKeyboard: () -> Unit,
) {
    fun decideAction(action: MemorySegment): Long {
        val request = requestOf(action)
        val isAllowed = host.allows(request)
        val isFile = isAllowed && WebKit.isTold(receiver = action, message = "shouldPerformDownload")
        val name = request.address.substringBefore('?')
        if (isFile) host.onEvent(DriverEvent.Offered(address = request.address, name = name))
        return ALLOWED.takeIf { isAllowed && !isFile } ?: REFUSED
    }

    fun decideResponse(response: MemorySegment): Long {
        val answer = ObjectiveC.ask(response, "response")
        if (ObjectiveC.flag(response, "canShowMIMEType") && !isFile(answer)) return ALLOWED
        val name = WebKit.textOf(answer, "suggestedFilename").orEmpty()
        host.onEvent(DriverEvent.Offered(address = WebKit.addressOf(answer), name = name))
        return REFUSED
    }

    fun onWindow(action: MemorySegment) {
        val _ = host.allows(requestOf(action))
    }

    fun onCommitted() {
        host.onEvent(DriverEvent.Moved(place()))
        tell()
    }

    fun onFinished() {
        host.onEvent(DriverEvent.Loaded(place()))
    }

    fun onFailed(failure: MemorySegment) {
        val code = ObjectiveC.number(failure, "code")
        if (code in harmless) return
        val known = mapOf(
            WebFailureReason.NotTrusted to (code in untrusted),
            WebFailureReason.NotAllowed to (code in forbidden),
        )
        val reason = known.filterValues { isMet -> isMet }.keys.firstOrNull() ?: WebFailureReason.NotLoaded
        val detail = WebKit.textOf(failure, "localizedDescription")
        host.onEvent(DriverEvent.Failed(WebFailure(reason = reason, detail = detail)))
    }

    fun onGone() {
        host.onEvent(DriverEvent.Failed(WebFailure(WebFailureReason.Crashed)))
    }

    fun onChanged(path: String?) {
        val isKeyboard = path == WebKitView.KEYBOARD
        if (isKeyboard) onKeyboard()
        if (!isKeyboard) tell()
    }

    private fun place(): String {
        val history = ObjectiveC.ask(view(), "backForwardList")
        return WebKit.addressOf(ObjectiveC.ask(history, "currentItem"))
    }

    private fun tell() {
        val web = view()
        if (ObjectiveC.isNil(web)) return
        host.onEvent(DriverEvent.Renamed(place()))
        val progress = ObjectiveC.decimal(web, "estimatedProgress").toFloat()
        val hasNext = ObjectiveC.flag(web, "canGoForward")
        host.onEvent(DriverEvent.Titled(WebKit.textOf(web, "title").orEmpty()))
        host.onEvent(DriverEvent.Progressed(isLoading = ObjectiveC.flag(web, "isLoading"), progress = progress))
        host.onEvent(DriverEvent.Remembered(hasPrevious = ObjectiveC.flag(web, "canGoBack"), hasNext = hasNext))
    }

    private fun requestOf(action: MemorySegment): NavigationRequest {
        val target = ObjectiveC.ask(action, "targetFrame")
        val type = ObjectiveC.number(action, "navigationType")
        val isNewWindow = ObjectiveC.isNil(target)
        val source = ObjectiveC.ask(action, "sourceFrame")
        return NavigationRequest(
            address = WebKit.addressOf(ObjectiveC.ask(action, "request")),
            source = WebKit.originOf(source),
            isMainFrame = isNewWindow || ObjectiveC.flag(target, "isMainFrame"),
            isPersonal = WebKit.isTold(receiver = action, message = "_isUserInitiated"),
            isReturning = type in returning,
            isRedirected = WebKit.isTold(receiver = action, message = "_isRedirect"),
            isNewWindow = isNewWindow,
            isFromFrame = !ObjectiveC.isNil(source) && !ObjectiveC.flag(source, "isMainFrame"),
        )
    }

    private fun isFile(response: MemorySegment): Boolean {
        val isWeb = ObjectiveC.flag(response, "isKindOfClass:", WebKit.type("NSHTTPURLResponse"))
        if (!isWeb) return false
        val header = ObjectiveC.string("Content-Disposition")
        val value = ObjectiveC.text(ObjectiveC.ask(response, "valueForHTTPHeaderField:", header)).orEmpty()
        return value.trimStart().startsWith(prefix = "attachment", ignoreCase = true)
    }

    companion object {
        const val REFUSED: Long = 0

        private const val ALLOWED: Long = 1

        private val returning: LongRange = 2L..3L
        private val harmless: Set<Long> = setOf(-999L, 102L)
        private val untrusted: LongRange = -1_206L..-1_200L
        private val forbidden: Set<Long> = setOf(104L, -1_022L)
    }
}
