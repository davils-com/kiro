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

import com.davils.kiro.platform.web.address.WebAddress
import com.davils.kiro.platform.web.address.WebOrigin
import com.davils.kiro.platform.web.bridge.WebBridgeBuilder
import com.davils.kiro.platform.web.drive.WebSurface
import com.davils.kiro.platform.web.page.WebContent
import com.davils.kiro.platform.web.page.WebEvent
import com.davils.kiro.platform.web.page.WebFailure
import com.davils.kiro.platform.web.page.WebFailureReason
import com.davils.kiro.platform.web.page.WebPageState
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.failure.attempted
import com.davils.kore.core.outcome.Outcome
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

internal class DrivenPage(private val host: PageHost, private val driver: WebDriver) : WebSurface {
    private val open = MutableStateFlow(true)

    override val state: StateFlow<WebPageState> = host.state.asStateFlow()

    override val events: SharedFlow<WebEvent> = host.events.asSharedFlow()

    override val surface: Any get() = driver.surface

    init {
        host.onReply = { reply, origin -> whileOpen { send(text = reply, origin = origin.toString()) } }
    }

    override fun load(content: WebContent) {
        when (content) {
            is WebContent.Page -> go(content.address)
            is WebContent.Resource -> go(host.files.addressOf(content.path))
            is WebContent.Text -> show(content.html)
        }
    }

    override fun reload() {
        val lost = host.lost
        val shown = host.state.value
        val isEmpty = shown.address == null && shown.failure?.reason == WebFailureReason.TooLarge
        if (lost != null) return go(lost)
        if (isEmpty) return
        val isGoing = shown.isLoading || shown.address != null
        host.state.update { state -> state.copy(isLoading = isGoing, failure = null) }
        whileOpen(WebDriver::reload)
    }

    override fun stop() {
        host.stay()
        whileOpen(WebDriver::stop)
    }

    override fun back() {
        whileOpen { move(-1) }
    }

    override fun forward() {
        whileOpen { move(1) }
    }

    override fun zoom(factor: Float) {
        if (factor.isNaN()) return
        val size = factor.coerceIn(minimumValue = SMALLEST, maximumValue = LARGEST)
        whileOpen {
            host.state.update { shown -> shown.copy(zoom = size) }
            zoom(size)
        }
    }

    override fun print() {
        whileOpen(WebDriver::print)
    }

    override suspend fun evaluate(script: String, origin: WebOrigin): Outcome<String, WebFailure> {
        val problem = problemOf(script = script, origin = origin)
        if (problem != null) return Outcome.Failure(WebFailure(problem))
        val answered = ScriptText.answered(script = script, origin = origin)
        val answer = attempted { withTimeoutOrNull(patience) { driver.evaluate(answered) } }
        val reason = WebFailureReason.TimedOut.takeIf { answer.isSuccess } ?: WebFailureReason.ScriptFailed
        return answer.getOrNull() ?: Outcome.Failure(WebFailure(reason))
    }

    override fun tell(name: String, text: String) {
        val origin = host.listener?.toString()
        val isPlain = name.length <= WebBridgeBuilder.LONGEST && name.none(Char::isISOControl)
        if (origin == null || !isPlain || text.length > BridgeCall.LONGEST) return
        whileOpen { send(text = BridgeReply.message(name = name, text = text), origin = origin) }
    }

    override suspend fun find(text: String, isBackward: Boolean): Boolean {
        if (!open.value) return false
        val found = attempted {
            withTimeoutOrNull(patience) { driver.find(text = text.take(SEARCH), isBackward = isBackward) }
        }
        return found.getOrNull() == true
    }

    override suspend fun close() {
        if (!open.compareAndSet(expect = true, update = false)) return
        host.close()
        withContext(NonCancellable) { val _ = attempted { driver.close() } }
    }

    private fun go(address: WebAddress) {
        whileOpen {
            if (host.enter(address)) load(address.toString())
        }
    }

    private fun show(html: String) {
        if (html.length > TEXT) return host.refuse(WebFailure(WebFailureReason.TooLarge))
        go(host.files.keep(html))
    }

    private fun problemOf(script: String, origin: WebOrigin): WebFailureReason? {
        val shown = host.state.value.address
        val problems = mapOf(
            WebFailureReason.Closed to !open.value,
            WebFailureReason.NotAllowed to !host.options.policy.isScriptAllowed,
            WebFailureReason.TooLarge to (script.length > BridgeCall.LONGEST),
            WebFailureReason.ScriptFailed to (shown?.origin != origin),
        )
        return problems.filterValues { isMet -> isMet }.keys.firstOrNull()
    }

    private fun whileOpen(action: WebDriver.() -> Unit) {
        if (open.value) driver.action()
    }

    private companion object {
        const val SMALLEST: Float = 0.25f
        const val LARGEST: Float = 5f
        const val SEARCH: Int = 1_000
        const val TEXT: Int = 16 * 1_048_576
        val patience: Duration = 30.seconds
    }
}
