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

package com.davils.kiro.platform.web.drive.internal.remote

import com.davils.kiro.platform.web.drive.internal.DriverEvent
import com.davils.kiro.platform.web.drive.internal.DriverHost
import com.davils.kiro.platform.web.drive.internal.ScriptText
import com.davils.kiro.platform.web.drive.internal.WebDriver
import com.davils.kiro.platform.web.page.WebFailure
import com.davils.kiro.platform.web.page.WebFailureReason
import com.davils.kore.core.outcome.Outcome
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.util.concurrent.ConcurrentHashMap
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

internal class RemoteDriver(
    private val host: DriverHost,
    private val setup: RemoteSetup,
    private val starter: RemoteStarter,
    private val patience: Duration = 30.seconds,
    viewOf: ((RemoteMessage) -> Unit) -> RemoteView,
) : WebDriver, RemotePost {
    private val gate = RemoteGate(host)
    private val answers = RemoteAnswers()
    private val listener =
        RemoteListener(host = host, gate = gate, answers = answers, dialect = setup.dialect, post = this)
    private val kept = ConcurrentHashMap<RemoteCommand, ByteArray>()
    private val starting = Mutex()

    @Volatile
    private var session: RemoteSession? = null

    @Volatile
    private var address: String? = null

    @Volatile
    private var isClosed: Boolean = false

    override val surface: RemoteView = viewOf(::tell)

    private val handlers: Map<RemoteEvent, (RemoteReader) -> Unit> = surface.handlers + listener.handlers

    suspend fun start(): WebFailure? {
        val opening = setup.message()
        val link = starter.start() ?: return WebFailure(WebFailureReason.EngineMissing)
        val ready = CompletableDeferred<WebFailure?>()
        val started = RemoteSession(
            link = link,
            onEvent = { reader -> onEvent(reader = reader, ready = ready) },
            onGone = { problem -> onGone(problem = problem, ready = ready) },
        )
        var failure: WebFailure? = WebFailure(WebFailureReason.TimedOut)
        session = started
        started.send(opening)
        started.start()
        try {
            val _ = withTimeoutOrNull(patience) { ready.join() }
            val _ = ready.complete(failure)
            failure = ready.await()
        } finally {
            if (failure != null) withContext(NonCancellable) { stopped(started) }
        }
        kept.values.forEach(started::send)
        return failure
    }

    override fun load(address: String) {
        open(address = address, isRestored = false)
    }

    override fun reload() {
        if (session != null) return tell(RemoteMessage(RemoteCommand.Reload))
        address?.let { last -> open(address = last, isRestored = true) }
    }

    override fun stop() {
        tell(RemoteMessage(RemoteCommand.Stop))
    }

    override fun move(steps: Int) {
        tell(RemoteMessage(RemoteCommand.Move).flag(steps < 0))
    }

    override fun zoom(factor: Float) {
        tell(RemoteMessage(RemoteCommand.Zoom).decimal(factor.toDouble()))
    }

    override fun print() {
        tell(RemoteMessage(RemoteCommand.Print))
    }

    override fun send(text: String, origin: String) {
        val call = "globalThis.${RemoteSetup.RECEIVE}?.(${ScriptText.quoted(text)});"
        val message = RemoteMessage(RemoteCommand.Send).text(ScriptText.guarded(script = call, origin = origin))
        val _ = session?.offer(message.sealed())
    }

    override suspend fun evaluate(script: String): Outcome<String, WebFailure> {
        if (session == null) return Outcome.Failure(WebFailure(WebFailureReason.Crashed))
        return answers.script { id ->
            val message = RemoteMessage(RemoteCommand.Evaluate).number(id)
            tell(message.text(setup.dialect.evaluation(script)))
        }
    }

    override suspend fun find(text: String, isBackward: Boolean): Boolean {
        if (session == null) return false
        return answers.search { id ->
            val message = RemoteMessage(RemoteCommand.Find).number(id)
            tell(message.flag(isBackward).text(setup.dialect.search(text = text, isBackward = isBackward)))
        }
    }

    override suspend fun close() {
        isClosed = true
        starting.withLock { session?.let { last -> stopped(last) } }
    }

    override fun tell(message: RemoteMessage) {
        val bytes = message.sealed()
        if (message.command in lasting) kept[message.command] = bytes
        session?.send(bytes)
    }

    override suspend fun deliver(message: () -> RemoteMessage?) {
        session?.deliver { message()?.sealed() }
    }

    private fun open(address: String, isRestored: Boolean) {
        this.address = address
        gate.onLoad(address = address, isRestored = isRestored)
        val message = RemoteMessage(RemoteCommand.Load).text(address)
        if (session != null) return tell(message)
        val _ = host.scope.launch {
            val problem = starting.withLock { restart() }
            problem?.let { failure -> host.onEvent(DriverEvent.Failed(failure)) } ?: tell(message)
        }
    }

    private suspend fun restart(): WebFailure? {
        if (session != null || isClosed) return null
        return start()
    }

    private fun onEvent(reader: RemoteReader, ready: CompletableDeferred<WebFailure?>) {
        val event = checkNotNull(RemoteEvent.of(reader.byte())) { "The engine speaks another language" }
        val isStarting = !ready.isCompleted
        val isFailed = isStarting && event == RemoteEvent.Failed
        if (isFailed || event == RemoteEvent.Ready) {
            val _ = ready.complete(reader.takeIf { isFailed }?.let(listener::failureOf))
            return
        }
        handlers[event]?.invoke(reader)
    }

    private fun onGone(problem: String?, ready: CompletableDeferred<WebFailure?>) {
        val isLost = ready.isCompleted
        session = null
        val _ = ready.complete(WebFailure(reason = WebFailureReason.EngineMissing, detail = problem))
        listener.onGone()
        surface.clear()
        if (isLost) host.onEvent(DriverEvent.Failed(WebFailure(WebFailureReason.Crashed)))
    }

    private suspend fun stopped(ended: RemoteSession) {
        session = null
        ended.close()
        listener.onGone()
        surface.clear()
        val _ = withTimeoutOrNull(farewell) { ended.join() }
    }

    private companion object {
        val farewell: Duration = 5.seconds
        val lasting: Set<RemoteCommand> = setOf(
            RemoteCommand.Resize,
            RemoteCommand.Show,
            RemoteCommand.Zoom,
            RemoteCommand.Focus,
            RemoteCommand.Attach,
            RemoteCommand.Place,
        )
    }
}
