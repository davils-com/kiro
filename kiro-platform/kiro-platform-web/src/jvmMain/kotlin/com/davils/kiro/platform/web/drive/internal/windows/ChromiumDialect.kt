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

package com.davils.kiro.platform.web.drive.internal.windows

import com.davils.kiro.platform.web.drive.internal.ScriptText
import com.davils.kiro.platform.web.drive.internal.remote.RemoteDialect
import com.davils.kiro.platform.web.drive.internal.remote.RemoteSetup
import com.davils.kiro.platform.web.page.WebFailure
import com.davils.kiro.platform.web.page.WebFailureReason
import com.davils.kiro.platform.web.policy.WebPolicy
import com.davils.kore.core.failure.isolated
import com.davils.kore.core.outcome.Outcome
import kotlin.uuid.Uuid

internal class ChromiumDialect(private val secret: String = Uuid.random().toHexString()) : RemoteDialect {
    override val here: String = "(globalThis === globalThis.top ? ${ScriptText.HERE} : '')"

    override val connect: String = "(receive) => { " +
        "Object.defineProperty(globalThis, '${RemoteSetup.RECEIVE}', { value: receive }); " +
        "const { stringify } = JSON; " +
        "const post = chrome.webview.postMessage.bind(chrome.webview); " +
        "return (text) => post(stringify(${ScriptText.quoted(secret)} + text)); }"

    override val relay: String = ""

    override fun filterOf(policy: WebPolicy): String = BrowserArguments.of(policy)

    override fun guardOf(policy: WebPolicy): String = PolicyScript.of(policy)

    override fun messageOf(text: String): String? {
        val written = text.takeIf { letters -> letters.startsWith('"') } ?: return null
        val said = isolated { JsonText(written).read() }.getOrNull() as? String
        return said?.takeIf { message -> message.startsWith(secret) }?.removePrefix(secret)
    }

    override fun evaluation(script: String): String {
        val expression = "(async () => {\n$script\n})()"
        return """{"expression":${ScriptText.quoted(expression)},"awaitPromise":true,"returnByValue":true}"""
    }

    override fun search(text: String, isBackward: Boolean): String =
        "globalThis.find(${ScriptText.quoted(text)}, false, $isBackward, true)"

    override fun answerOf(isDone: Boolean, text: String): Outcome<String, WebFailure> {
        val answer = isolated { JsonText(text).read() }.getOrNull() as? Map<*, *>
        val problem = answer?.get("exceptionDetails") as? Map<*, *>
        val result = answer?.get("result") as? Map<*, *>
        val value = result?.get("value") as? String
        val isGood = isDone && problem == null && value != null
        val failure = WebFailure(reason = WebFailureReason.ScriptFailed, detail = problem?.let(::detailOf))
        return Outcome.Success(value.orEmpty()).takeIf { isGood } ?: Outcome.Failure(failure)
    }

    private fun detailOf(problem: Map<*, *>): String? {
        val thrown = problem["exception"] as? Map<*, *>
        val said = listOf(thrown?.get("description"), thrown?.get("value"), problem["text"])
        return said.firstNotNullOfOrNull { words -> words as? String }
    }
}
