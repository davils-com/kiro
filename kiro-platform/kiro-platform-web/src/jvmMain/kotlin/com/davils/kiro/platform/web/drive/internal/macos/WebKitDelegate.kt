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

import com.davils.kiro.platform.foreign.Foreign
import com.davils.kiro.platform.foreign.builtOn
import com.davils.kiro.platform.foreign.macos.ObjectiveC
import com.davils.kiro.platform.foreign.macos.ObjectiveMethod
import com.davils.kiro.platform.web.page.WebDialogKind
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.annotation.DavilsPlatformBinding
import java.lang.foreign.MemoryLayout
import java.lang.foreign.MemorySegment
import java.lang.foreign.ValueLayout
import java.util.concurrent.ConcurrentHashMap

@DavilsPlatformBinding
internal object WebKitDelegate {
    private const val DECIDE_ACTION: String = "webView:decidePolicyForNavigationAction:decisionHandler:"
    private const val DECIDE_RESPONSE: String = "webView:decidePolicyForNavigationResponse:decisionHandler:"
    private const val OBSERVE: String = "observeValueForKeyPath:ofObject:change:context:"
    private const val DECIDING: String = "v@:@@@?"
    private const val ALERT: String =
        "webView:runJavaScriptAlertPanelWithMessage:initiatedByFrame:completionHandler:"
    private const val CONFIRM: String =
        "webView:runJavaScriptConfirmPanelWithMessage:initiatedByFrame:completionHandler:"
    private const val PROMPT: String =
        "webView:runJavaScriptTextInputPanelWithPrompt:defaultText:initiatedByFrame:completionHandler:"
    private const val CAPTURE: String =
        "webView:requestMediaCapturePermissionForOrigin:initiatedByFrame:type:decisionHandler:"
    private const val SCREEN: String =
        "_webView:requestDisplayCapturePermissionForOrigin:initiatedByFrame:withSystemAudio:decisionHandler:"
    private const val PLACE: String =
        "webView:requestGeolocationPermissionForOrigin:initiatedByFrame:decisionHandler:"
    private const val ASKING: String = "v@:@@@@?"
    private const val TWO: String = "v@:@@"
    private const val THREE: String = "v@:@@@"
    private const val FIRST: Int = 2
    private const val SECOND: Int = 3
    private const val THIRD: Int = 4
    private const val FOURTH: Int = 5
    private const val FIFTH: Int = 6

    private val listeners = ConcurrentHashMap<Long, WebKitListener>()

    private val type: MemorySegment by lazy {
        ObjectiveC.extend(name = "KiroWebDelegate", parent = WebKit.type("NSObject"), methods = methods())
    }

    fun create(listener: WebKitListener): MemorySegment {
        val created = ObjectiveC.ask(ObjectiveC.ask(type, "alloc"), "init")
        listeners[created.address()] = listener
        return created
    }

    fun dispose(delegate: MemorySegment) {
        listeners.remove(delegate.address())
        ObjectiveC.release(delegate)
    }

    private fun methods(): List<ObjectiveMethod> =
        listOf(navigation(), dialogs(), content(), windows(), wishes()).flatten()

    private fun navigation(): List<ObjectiveMethod> = listOf(
        moving(message = DECIDE_ACTION, types = DECIDING) { page, values ->
            decide(handler = values[THIRD], refusal = WebKitNavigation.REFUSED) { page?.decideAction(values[SECOND]) }
        },
        moving(message = DECIDE_RESPONSE, types = DECIDING) { page, values ->
            decide(handler = values[THIRD], refusal = WebKitNavigation.REFUSED) { page?.decideResponse(values[SECOND]) }
        },
        moving(message = "webView:didCommitNavigation:", types = TWO) { page, _ -> page?.onCommitted() },
        moving(message = "webView:didFinishNavigation:", types = TWO) { page, _ -> page?.onFinished() },
        moving(message = "webView:didFailProvisionalNavigation:withError:", types = THREE) { page, values ->
            page?.onFailed(values[THIRD])
        },
        moving(message = "webView:didFailNavigation:withError:", types = THREE) { page, values ->
            page?.onFailed(values[THIRD])
        },
        moving(message = "webViewWebContentProcessDidTerminate:", types = "v@:@") { page, _ -> page?.onGone() },
        moving(message = OBSERVE, types = "v@:@@@^v") { page, values ->
            page?.onChanged(ObjectiveC.text(values[FIRST]))
        },
    )

    private fun dialogs(): List<ObjectiveMethod> = listOf(
        showing(message = ALERT, types = ASKING) { page, values ->
            ask(page = page, dialog = plain(kind = WebDialogKind.Message, values = values))
        },
        showing(message = CONFIRM, types = ASKING) { page, values ->
            ask(page = page, dialog = plain(kind = WebDialogKind.Question, values = values))
        },
        showing(message = PROMPT, types = "v@:@@@@@?") { page, values ->
            val dialog = WebKitDialog(
                kind = WebDialogKind.Input,
                text = values[SECOND],
                suggestion = values[THIRD],
                frame = values[FOURTH],
                handler = values[FIFTH],
            )
            ask(page = page, dialog = dialog)
        },
    )

    private fun content(): List<ObjectiveMethod> = listOf(
        showing(message = "userContentController:didReceiveScriptMessage:", types = TWO) { page, values ->
            page?.onMessage(values[SECOND])
        },
        showing(message = "webView:startURLSchemeTask:", types = TWO) { page, values ->
            page?.onTask(values[SECOND])
        },
        showing(message = "webView:stopURLSchemeTask:", types = TWO) { page, values ->
            page?.onTaskStopped(values[SECOND])
        },
    )

    private fun wishes(): List<ObjectiveMethod> {
        val capture = Foreign.callback(asking(ValueLayout.JAVA_LONG)) { arguments ->
            val values = pointersOf(arguments)
            val type = arguments[FOURTH] as? Long ?: 0L
            decide(handler = values[FIFTH], refusal = WebKitContent.REFUSED) {
                contentOf(values)?.decideCapture(origin = values[SECOND], frame = values[THIRD], type = type)
            }
            null
        }
        val screen = Foreign.callback(asking(ValueLayout.JAVA_INT)) { arguments ->
            ObjectiveC.run(pointersOf(arguments)[FIFTH], WebKitContent.SCREEN_REFUSED)
            null
        }
        val place = showing(message = PLACE, types = ASKING) { page, values ->
            decide(handler = values[FOURTH], refusal = WebKitContent.REFUSED) {
                page?.decidePlace(origin = values[SECOND], frame = values[THIRD])
            }
        }
        return listOf(
            ObjectiveMethod(message = CAPTURE, types = "v@:@@@q@?", function = capture),
            ObjectiveMethod(message = SCREEN, types = "v@:@@@B@?", function = screen),
            place,
        )
    }

    private fun asking(what: MemoryLayout): List<MemoryLayout> =
        List(FIFTH + 1) { index -> what.takeIf { index == FOURTH } ?: ValueLayout.ADDRESS }

    private fun windows(): List<ObjectiveMethod> {
        val window = Foreign.callback(List(FIFTH) { ValueLayout.ADDRESS }, ValueLayout.ADDRESS) { arguments ->
            val values = pointersOf(arguments)
            navigationOf(values)?.onWindow(values[THIRD])
            MemorySegment.NULL
        }
        return listOf(
            ObjectiveMethod(
                message = "webView:createWebViewWithConfiguration:forNavigationAction:windowFeatures:",
                types = "@@:@@@@",
                function = window,
            ),
        )
    }

    private fun plain(kind: WebDialogKind, values: List<MemorySegment>): WebKitDialog = WebKitDialog(
        kind = kind,
        text = values[SECOND],
        suggestion = MemorySegment.NULL,
        frame = values[THIRD],
        handler = values[FOURTH],
    )

    private fun ask(page: WebKitContent?, dialog: WebKitDialog) {
        if (page == null) return dialog.answer(null)
        builtOn({ dialog.answer(null) }) { page.onDialog(dialog) }
    }

    private fun decide(handler: MemorySegment, refusal: Long, decision: () -> Long?) {
        var decided = refusal
        try {
            decided = decision() ?: refusal
        } finally {
            ObjectiveC.run(handler, decided)
        }
    }

    private fun navigationOf(values: List<MemorySegment>): WebKitNavigation? {
        val listener = listeners[values.first().address()]
        return listener?.navigation
    }

    private fun contentOf(values: List<MemorySegment>): WebKitContent? {
        val listener = listeners[values.first().address()]
        return listener?.content
    }

    private fun moving(
        message: String,
        types: String,
        action: (WebKitNavigation?, List<MemorySegment>) -> Unit,
    ): ObjectiveMethod = method(message = message, types = types) { values -> action(navigationOf(values), values) }

    private fun showing(
        message: String,
        types: String,
        action: (WebKitContent?, List<MemorySegment>) -> Unit,
    ): ObjectiveMethod = method(message = message, types = types) { values -> action(contentOf(values), values) }

    private fun method(message: String, types: String, action: (List<MemorySegment>) -> Unit): ObjectiveMethod {
        val count = message.count { letter -> letter == ':' } + FIRST
        val parameters = List<MemoryLayout>(count) { ValueLayout.ADDRESS }
        val function = Foreign.callback(parameters) { arguments ->
            action(pointersOf(arguments))
            null
        }
        return ObjectiveMethod(message = message, types = types, function = function)
    }

    private fun pointersOf(arguments: Array<Any?>): List<MemorySegment> =
        arguments.map { argument -> argument as? MemorySegment ?: MemorySegment.NULL }
}
