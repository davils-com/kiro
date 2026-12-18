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

package com.davils.kiro.application.addon.navigation.host.internal

import com.davils.kiro.application.addon.navigation.link.LinkTarget
import com.davils.kiro.application.addon.navigation.link.Links
import com.davils.kiro.application.addon.navigation.stack.EntryId
import com.davils.kiro.application.addon.navigation.window.WindowHandle
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

internal class BrowserHistory(
    private val links: Links,
    private val window: WindowHandle,
    private val browser: BrowserApi,
    private val basePath: String,
) {
    private val trail: MutableList<EntryId?> = mutableListOf()
    private var current: Int = 0
    private var expected: Int? = null
    private var depth: Int? = null
    private var written: String? = null

    suspend fun run() {
        val events = Channel<HistoryEvent>(Channel.UNLIMITED)
        val stop = browser.listen { marker -> val _ = events.trySend(HistoryEvent.Popped(marker)) }
        try {
            start()
            coroutineScope {
                val _ = launch { window.pages.stack.collect { _ -> events.send(HistoryEvent.Changed) } }
                for (event in events) handle(event)
            }
        } finally {
            stop()
        }
    }

    override fun toString(): String = "BrowserHistory(${window.id}, position=$current)"

    private suspend fun handle(event: HistoryEvent) {
        when (event) {
            HistoryEvent.Changed -> reconcile()
            is HistoryEvent.Popped -> popped(event.marker)
        }
    }

    private suspend fun start() {
        current = browser.marker ?: 0
        fill(current)
        val location = localOf(browser.location)
        if (location != links.linkOf(window)?.text) {
            val _ = links.open(text = location, target = LinkTarget.Window(window.id))
        }
    }

    private fun reconcile() {
        val stack = window.pages.stack.value
        val top = stack.top
        if (expected != null || top == null) return
        val previous = depth
        depth = stack.entries.size
        val earlier = trail.subList(fromIndex = 0, toIndex = current + 1).lastIndexOf(top.id)
        val isDeeper = previous != null && stack.entries.size > previous
        when {
            earlier == current -> rewrite()
            earlier >= 0 -> traverse(delta = earlier - current)
            isDeeper -> push(top.id)
            !isDeeper -> replaced(top.id)
        }
    }

    private suspend fun popped(marker: Int?) {
        val awaited = expected
        expected = null
        when {
            marker == null -> arrived()
            marker == awaited -> returned()
            marker != awaited -> visited(marker)
        }
    }

    private fun returned() {
        written = browser.location
        reconcile()
    }

    private suspend fun visited(marker: Int) {
        val before = current
        current = marker
        fill(marker)
        when (moved(marker = marker, before = before)) {
            true -> {
                written = browser.location
                settle()
            }

            false -> {
                traverse(delta = before - marker)
            }
        }
    }

    private suspend fun moved(marker: Int, before: Int): Boolean {
        val pages = window.pages
        val stack = pages.stack.value
        val earlier = stack.entries.dropLast(1)
        val target = earlier.lastOrNull { entry -> entry.id == trail[marker] }
        if (target != null) return pages.backTo(target.id).isSuccess
        val isForward = marker == before + 1 && stack.hasForward
        return when (isForward) {
            true -> pages.forward().isSuccess
            false -> open()
        }
    }

    private fun replaced(id: EntryId) {
        trail[current] = id
        rewrite()
    }

    private suspend fun arrived() {
        current += 1
        val isOpened = open()
        if (!isOpened) return traverse(delta = -1)
        trim()
        trail += null
        written = null
        settle()
    }

    private suspend fun open(): Boolean {
        val location = localOf(browser.location)
        if (location == links.linkOf(window)?.text) return true
        return links.open(text = location, target = LinkTarget.Window(window.id)).isSuccess
    }

    private fun settle() {
        val stack = window.pages.stack.value
        trail[current] = stack.top?.id
        depth = stack.entries.size
        rewrite()
    }

    private fun push(id: EntryId) {
        current += 1
        trim()
        trail += id
        val url = urlOf()
        written = url
        browser.push(marker = current, url = url)
    }

    private fun rewrite() {
        val url = urlOf()
        if (url == written) return
        written = url
        browser.replace(marker = current, url = url)
    }

    private fun traverse(delta: Int) {
        current += delta
        expected = current
        browser.go(delta)
    }

    private fun urlOf(): String = links.linkOf(window)?.let { link -> basePath + link.text } ?: browser.location

    private fun localOf(location: String): String {
        val isBased = basePath.isNotEmpty() && location.startsWith(basePath)
        if (!isBased) return location
        return location.removePrefix(basePath).ifEmpty { "/" }
    }

    private fun fill(position: Int) {
        while (trail.size <= position) trail += null
    }

    private fun trim() {
        while (trail.size > current) trail.removeAt(trail.lastIndex)
    }
}
