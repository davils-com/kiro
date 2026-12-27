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

@file:OptIn(ExperimentalWasmJsInterop::class)

package com.davils.kiro.platform.web.drive.internal

import com.davils.kiro.platform.web.address.WebAddress
import com.davils.kiro.platform.web.address.WebOrigin
import com.davils.kiro.platform.web.page.WebFailure
import com.davils.kiro.platform.web.page.WebFailureReason
import com.davils.kiro.platform.web.policy.WebProfile
import com.davils.kore.core.outcome.Outcome
import kotlinx.coroutines.launch
import kotlin.uuid.Uuid

internal class FrameDriver private constructor(private val host: DriverHost) : WebDriver {
    private val rules = FrameRules(host.options.policy)
    private val shell: JsAny =
        FrameScripts.create(security = rules.host, onLoad = ::finish, onMessage = ::hear, onRefuse = ::refuse)
    private var shown: WebAddress? = null
    private var turn: Int = 0

    override val surface: JsAny = FrameScripts.element(shell)

    override fun load(address: String) {
        val target = WebAddress.parse(address) ?: return
        turn += 1
        val number = turn
        if (target.origin.scheme != WebOrigin.SCHEME) return show(address = target, text = null, key = null)
        val _ = host.scope.launch {
            host.serve(address) { file -> if (number == turn) open(address = target, file = file) }
        }
    }

    override fun reload() {
        shown?.let { address -> load(address.toString()) }
    }

    override fun stop() {
        turn += 1
        host.onEvent(DriverEvent.Progressed(isLoading = false, progress = 0f))
    }

    override fun move(steps: Int): Unit = Unit

    override fun print(): Unit = Unit

    override fun zoom(factor: Float) {
        FrameScripts.zoom(shell, factor.toDouble())
    }

    override fun send(text: String, origin: String) {
        val target = origin.takeUnless { origin == WebOrigin.Application.toString() }
        FrameScripts.send(shell = shell, text = text, origin = target)
    }

    override suspend fun evaluate(script: String): Outcome<String, WebFailure> =
        Outcome.Failure(WebFailure(WebFailureReason.Unsupported))

    override suspend fun find(text: String, isBackward: Boolean): Boolean = false

    override suspend fun close() {
        FrameScripts.close(shell)
    }

    private fun open(address: WebAddress, file: ServedFile) {
        if (!file.isFound) return host.onEvent(DriverEvent.Failed(WebFailure(WebFailureReason.NotLoaded)))
        val secret = Uuid.random().toHexString()
        val bridge = secret.takeIf { host.hears(address.origin) }?.let { key -> bridgeOf(address.origin, key) }
        val content = FrameContent.of(file = file, security = rules.content, bridge = bridge.orEmpty())
        val unknown = WebFailure(reason = WebFailureReason.Unsupported, detail = file.mediaType)
        if (content == null) return host.onEvent(DriverEvent.Failed(unknown))
        show(address = address, text = content.text, key = secret.takeIf { content.hasBridge })
    }

    private fun show(address: WebAddress, text: String?, key: String?) {
        shown = address
        host.onEvent(DriverEvent.Moved(address.toString()))
        val target = FrameTarget(
            address = address.toString(),
            text = text,
            key = key,
            sandbox = rules.sandboxOf(origin = address.origin, here = FrameScripts.host()),
            permissions = rules.permissionsOf(address.origin),
            isTemporary = host.options.policy.profile == WebProfile.Temporary,
        )
        FrameScripts.show(shell, target)
    }

    private fun bridgeOf(origin: WebOrigin, key: String): String {
        val connect = "(receive) => { " +
            "document.currentScript.remove(); " +
            "const { port1, port2 } = new MessageChannel(); " +
            "port1.onmessage = ({ data }) => receive(data); " +
            "parent.postMessage({ kiro: ${ScriptText.quoted(key)} }, '*', [port2]); " +
            "return (text) => port1.postMessage(text); }"
        val here = ScriptText.quoted(origin.toString())
        return "<script>${BridgeScript.of(rules = host.options.policy.bridge, connect = connect, here = here)}</script>"
    }

    private fun finish(isFirst: Boolean) {
        val address = shown ?: return
        host.onEvent(DriverEvent.Strayed.takeUnless { isFirst } ?: DriverEvent.Loaded(address.toString()))
    }

    private fun hear(origin: String?, text: String) {
        val foreign = origin?.let(WebOrigin::parse)?.takeIf { asking -> asking.scheme != WebOrigin.SCHEME }
        val asking = foreign ?: shown?.origin.takeIf { origin == null }
        if (host.hears(asking)) host.onEvent(DriverEvent.Called(origin = asking, text = text))
    }

    private fun refuse(address: String) {
        host.onEvent(DriverEvent.Refused(address))
    }

    companion object : DriverOpener {
        override suspend fun open(host: DriverHost): Outcome<WebDriver, WebFailure> = Outcome.Success(FrameDriver(host))
    }
}
