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

import com.davils.kiro.platform.foreign.builtOn
import com.davils.kiro.platform.foreign.macos.Completions
import com.davils.kiro.platform.foreign.macos.ObjectiveC
import com.davils.kiro.platform.foreign.releaseAll
import com.davils.kiro.platform.web.drive.internal.DriverEvent
import com.davils.kiro.platform.web.drive.internal.DriverHost
import com.davils.kiro.platform.web.drive.internal.ScriptText
import com.davils.kiro.platform.web.drive.internal.WebDriver
import com.davils.kiro.platform.web.page.WebFailure
import com.davils.kiro.platform.web.page.WebFailureReason
import com.davils.kiro.platform.web.policy.WebProfile
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.annotation.DavilsPlatformBinding
import com.davils.kore.core.failure.isolated
import com.davils.kore.core.outcome.Outcome
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.withTimeoutOrNull
import java.lang.foreign.MemorySegment
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

@DavilsPlatformBinding
internal class WebKitDriver(private val host: DriverHost, filter: MemorySegment) : WebDriver {
    private val tasks = WebKitTasks(host)
    private val container: MemorySegment = WebKitContainer.create()
    private var web: MemorySegment = MemorySegment.NULL
    private var onKeyboard: () -> Unit = {}

    private val delegate: MemorySegment = builtOn({ WebKitContainer.dispose(container) }) {
        WebKitDelegate.create(
            WebKitListener(
                navigation = WebKitNavigation(host = host, view = { web }, onKeyboard = { onKeyboard() }),
                content = WebKitContent(host = host, tasks = tasks),
            ),
        )
    }

    init {
        builtOn(::abandon) {
            web = WebKitSetup(policy = host.options.policy, delegate = delegate, filter = filter).webView()
        }
    }

    override val surface: WebKitView = WebKitView(web = web, container = container, observer = delegate)

    init {
        onKeyboard = surface::look
    }

    override fun load(address: String) {
        visit { view ->
            val url = WebKit.url(address)
            check(!ObjectiveC.isNil(url)) { "WebKit knows no such address" }
            ObjectiveC.tell(view, "loadRequest:", requestOf(url))
        }
    }

    override fun reload() {
        visit { view -> ObjectiveC.tell(view, "reload") }
    }

    override fun stop() {
        act { view -> ObjectiveC.tell(view, "stopLoading") }
    }

    override fun move(steps: Int) {
        visit { view -> ObjectiveC.tell(view, "goBack".takeIf { steps < 0 } ?: "goForward") }
    }

    override fun zoom(factor: Float) {
        act { view -> ObjectiveC.tell(view, "setPageZoom:", factor.toDouble()) }
    }

    override fun print() {
        act(WebKitPrinter::print)
    }

    override fun send(text: String, origin: String) {
        val call = "globalThis.${WebKitSetup.RECEIVE}?.(${ScriptText.quoted(text)})"
        val script = ScriptText.guarded(script = call, origin = origin)
        MainThread.post { shown()?.let { view -> run(view = view, script = script) { _, _ -> } } }
    }

    override suspend fun evaluate(script: String): Outcome<String, WebFailure> {
        val closed: Outcome<String, WebFailure> = Outcome.Failure(WebFailure(WebFailureReason.Closed))
        val failed = Outcome.Failure(WebFailure(WebFailureReason.ScriptFailed))
        return asked(closed = closed, failed = failed) { view, onDone ->
            run(view = view, script = script) { result, failure ->
                onDone(answerOf(result = result, failure = failure))
            }
        }
    }

    override suspend fun find(text: String, isBackward: Boolean): Boolean = asked(false) { view, onDone ->
        val settings = ObjectiveC.autoreleased(WebKit.create("WKFindConfiguration"))
        ObjectiveC.tell(settings, "setBackwards:", WebKit.flag(isBackward))
        val done = Completions.of { result, _ ->
            onDone(!ObjectiveC.isNil(result) && ObjectiveC.flag(result, "matchFound"))
        }
        val message = "findString:withConfiguration:completionHandler:"
        ObjectiveC.tell(view, message, ObjectiveC.string(text), settings, done)
    }

    override suspend fun close() {
        val isStored = host.options.policy.profile is WebProfile.Stored
        if (isStored) {
            val _ = withTimeoutOrNull(saving) { asked(closed = Unit, action = WebKitCookies::save) }
        }
        MainThread.run(action = ::release)
    }

    fun release() {
        val view = web
        web = MemorySegment.NULL
        if (ObjectiveC.isNil(view)) return
        releaseAll(
            { WebKitSetup.release(view = view, delegate = delegate) },
            tasks::close,
            surface::close,
            { WebKitDelegate.dispose(delegate) },
        )
    }

    private fun abandon() {
        releaseAll({ WebKitDelegate.dispose(delegate) }, { WebKitContainer.dispose(container) })
    }

    private fun act(action: (MemorySegment) -> Unit) {
        MainThread.insist { shown()?.let(action) }
    }

    private fun visit(action: (MemorySegment) -> Unit) {
        MainThread.insist {
            val visited = isolated { shown()?.let(action) }
            if (visited.isFailure) host.onEvent(DriverEvent.Failed(WebFailure(WebFailureReason.NotLoaded)))
        }
    }

    private fun shown(): MemorySegment? = web.takeUnless(ObjectiveC::isNil)

    private suspend fun <T> asked(closed: T, failed: T = closed, action: (MemorySegment, (T) -> Unit) -> Unit): T {
        val done = CompletableDeferred<T>()
        val onDone: (T) -> Unit = { answer -> val _ = done.complete(answer) }
        MainThread.insist {
            val asked = isolated { shown()?.let { view -> action(view, onDone) } ?: onDone(closed) }
            if (asked.isFailure) onDone(failed)
        }
        return done.await()
    }

    private fun requestOf(url: MemorySegment): MemorySegment =
        ObjectiveC.ask(WebKit.type("NSURLRequest"), "requestWithURL:", url)

    private fun run(view: MemorySegment, script: String, onDone: (MemorySegment, MemorySegment) -> Unit) {
        ObjectiveC.tell(
            view,
            "callAsyncJavaScript:arguments:inFrame:inContentWorld:completionHandler:",
            ObjectiveC.string(script),
            MemorySegment.NULL,
            MemorySegment.NULL,
            ObjectiveC.ask(WebKit.type("WKContentWorld"), "pageWorld"),
            Completions.of(onDone),
        )
    }

    private fun answerOf(result: MemorySegment, failure: MemorySegment): Outcome<String, WebFailure> {
        val text = ObjectiveC.text(string = result, limit = ScriptText.LONGEST_ANSWER)
        if (text != null) return Outcome.Success(text)
        val detail = WebKit.textOf(failure, "localizedDescription")
        return Outcome.Failure(WebFailure(reason = WebFailureReason.ScriptFailed, detail = detail))
    }

    private companion object {
        val saving: Duration = 5.seconds
    }
}
