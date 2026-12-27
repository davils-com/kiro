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

package com.davils.kiro.ui.web.view

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.davils.kiro.platform.web.address.WebOrigin
import com.davils.kiro.platform.web.engine.WebCapabilities
import com.davils.kiro.platform.web.engine.WebEngine
import com.davils.kiro.platform.web.engine.WebOptions
import com.davils.kiro.platform.web.page.WebContent
import com.davils.kiro.platform.web.page.WebEvent
import com.davils.kiro.platform.web.page.WebFailure
import com.davils.kiro.platform.web.page.WebFailureReason
import com.davils.kiro.platform.web.page.WebNavigation
import com.davils.kiro.platform.web.page.WebPage
import com.davils.kiro.platform.web.page.WebPageState
import com.davils.kiro.ui.web.surface.internal.PagePlaces
import com.davils.kore.core.outcome.Outcome
import com.davils.kore.core.outcome.fold
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * The page of a [WebView]: where it goes, what can be seen of it from outside and what it exchanges with the
 * application.
 *
 * [rememberWebViewState] holds one for as long as it is composed. A state made by hand has a page while [keep] runs.
 * Use it from the thread of the user interface.
 *
 * @param engine the engine that shows the page.
 * @property options what the page may do and what the application offers it.
 * @param content what to open first, or `null` for nothing.
 * @since 1.0.0
 */
@Stable
public class WebViewState(
    private val engine: WebEngine,
    public val options: WebOptions = WebOptions(),
    content: WebContent? = null,
) : WebNavigation {
    private val attempts = MutableStateFlow(0)
    private val heard = MutableSharedFlow<WebEvent>(
        extraBufferCapacity = EVENTS,
        onBufferOverflow = BufferOverflow.DROP_OLDEST,
    )
    private var wanted: WebContent? = content

    internal var opened: WebPage? by mutableStateOf(null)
        private set

    internal var places: PagePlaces by mutableStateOf(PagePlaces())
        private set

    /**
     * What the engine can do here.
     *
     * @since 1.0.0
     */
    public val capabilities: WebCapabilities get() = engine.capabilities

    /**
     * What can be seen of the page from outside.
     *
     * @since 1.0.0
     */
    public var page: WebPageState by mutableStateOf(WebPageState())
        private set

    /**
     * What only the application can deal with, such as a window or a file the page asks for. Events are not kept for a
     * collector that comes later.
     *
     * @since 1.0.0
     */
    public val events: SharedFlow<WebEvent> = heard.asSharedFlow()

    /**
     * Opens the page and keeps it until the caller is cancelled, which closes it.
     *
     * @since 1.0.0
     */
    public suspend fun keep() {
        attempts.collectLatest {
            engine.open(options).fold(
                onSuccess = { created -> follow(created) },
                onFailure = { failure -> page = left(failure) },
            )
        }
    }

    override fun load(content: WebContent) {
        wanted = content
        opened?.load(content)
    }

    /**
     * Loads the page again, or tries again to open one when that did not work.
     *
     * @since 1.0.0
     */
    override fun reload() {
        val current = opened
        if (current != null) return current.reload()
        page = page.copy(failure = null)
        attempts.update { count -> count + 1 }
    }

    override fun stop() {
        opened?.stop()
    }

    override fun back() {
        opened?.back()
    }

    override fun forward() {
        opened?.forward()
    }

    /**
     * Shows the page larger or smaller.
     *
     * @param factor the size, where 1 is its own size. It is held between a quarter and five.
     * @since 1.0.0
     */
    public fun zoom(factor: Float) {
        opened?.zoom(factor)
    }

    /**
     * Opens the dialog of the operating system for printing.
     *
     * @since 1.0.0
     */
    public fun print() {
        opened?.print()
    }

    /**
     * Runs a script in the page, if it is the one of [origin].
     *
     * @param script the body of an asynchronous function in JavaScript, such as `return document.title`. Never put a
     *   text from elsewhere into it; hand it over with [tell].
     * @param origin the origin the script is for.
     * @return what the script returned as JSON, or why it did not run.
     * @since 1.0.0
     */
    public suspend fun evaluate(script: String, origin: WebOrigin): Outcome<String, WebFailure> =
        opened?.evaluate(script = script, origin = origin) ?: Outcome.Failure(WebFailure(WebFailureReason.Closed))

    /**
     * Sends a message to the page, which hears it with `kiro.on(name, listener)`. Pages the policy does not name for
     * the bridge hear nothing, and a page that does not keep up loses what comes too fast.
     *
     * @param name what the message is about.
     * @param text the message, such as JSON.
     * @since 1.0.0
     */
    public fun tell(name: String, text: String) {
        opened?.tell(name = name, text = text)
    }

    /**
     * Finds a text in the page, marks it and scrolls to it. Finding the same text again goes on to the next place.
     *
     * @param text the text. An empty one takes the mark away.
     * @param isBackward whether to look towards the start.
     * @return whether the text was found.
     * @since 1.0.0
     */
    public suspend fun find(text: String, isBackward: Boolean = false): Boolean =
        opened?.find(text = text, isBackward = isBackward) == true

    private suspend fun follow(created: WebPage) {
        places = PagePlaces()
        opened = created
        try {
            coroutineScope {
                launch { created.state.collect { state -> page = state } }
                launch { created.events.collect(heard::emit) }
                wanted?.let(created::load)
            }
        } finally {
            opened = null
            page = left(page.failure)
            withContext(NonCancellable) { created.close() }
        }
    }

    private fun left(failure: WebFailure?): WebPageState =
        WebPageState(address = page.address, title = page.title, zoom = page.zoom, failure = failure)

    private companion object {
        const val EVENTS: Int = 64
    }
}
