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

package com.davils.kiro.ui.transfer.drag.internal

import com.davils.kiro.ui.transfer.drag.TransferAction

internal object BrowserDrag {
    private var isWatched: Boolean = false
    private var dropped: JsAny? = null
    private var settled: TransferAction? = null

    var session: DragSession? = null
        private set

    fun begin(session: DragSession) {
        this.session = session
        settled = null
        val links = session.content.links.joinToString(separator = "\r\n")
        onStart { event -> offer(event, session.content.text ?: links, links) }
        onEnd { effect -> finish(session, effect) }
    }

    fun watch() {
        if (isWatched) return
        isWatched = true
        onDrop { data ->
            isWatched = false
            dropped = data
        }
    }

    fun watchEnd(onEnd: () -> Unit) {
        onGone(onEnd)
    }

    fun settle(action: TransferAction?) {
        settled = action
    }

    fun takeDropped(): JsAny? {
        val data = dropped
        dropped = null
        return data
    }

    override fun toString(): String = "BrowserDrag(isRunning=${session != null})"

    private fun finish(ended: DragSession, effect: String) {
        if (session === ended) session = null
        val isTakenOutside = settled == null && effect == "copy"
        val action = settled ?: TransferAction.Copy.takeIf { isTakenOutside }
        settled = null
        ended.onFinish(action)
    }
}

@JsFun("(listener) => window.addEventListener('dragstart', listener, { once: true })")
private external fun onStart(listener: (JsAny) -> Unit)

@JsFun(
    "(listener) => window.addEventListener('dragend', (event) => listener(event.dataTransfer ? " +
        "event.dataTransfer.dropEffect : 'none'), { capture: true, once: true })",
)
private external fun onEnd(listener: (String) -> Unit)

@JsFun(
    "(listener) => window.addEventListener('drop', (event) => listener(event.dataTransfer), " +
        "{ capture: true, once: true })",
)
private external fun onDrop(listener: (JsAny?) -> Unit)

@JsFun(
    """(listener) => { const ending = new AbortController();
        const options = { capture: true, signal: ending.signal };
        const isCanvas = (node) => node && node.tagName === "CANVAS";
        const end = () => { ending.abort(); listener(); };
        const leave = (event) => { const stays = isCanvas(event.relatedTarget) ||
        !isCanvas(event.composedPath()[0]); if (!stays) end(); };
        window.addEventListener("dragleave", leave, options);
        window.addEventListener("dragend", end, options);
        window.addEventListener("drop", () => ending.abort(), options); }""",
)
private external fun onGone(listener: () -> Unit)

@JsFun(
    "(event, text, links) => { const data = event.dataTransfer; if (!data) return; " +
        "if (text !== '') data.setData('text/plain', text); " +
        "if (links !== '') data.setData('text/uri-list', links); }",
)
private external fun offer(event: JsAny, text: String, links: String)
