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
import com.davils.kiro.application.addon.navigation.stack.BackStack
import com.davils.kiro.application.addon.navigation.stack.Entry
import com.davils.kiro.application.addon.navigation.stack.EntryId
import com.davils.kiro.application.addon.navigation.window.WindowHandle
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

internal class BrowserHistory(
    private val links: Links,
    private val window: WindowHandle,
    private val browser: BrowserApi,
    basePath: String,
) {
    private val trail: MutableList<EntryId?> = mutableListOf()
    private val addresses: BrowserAddresses =
        BrowserAddresses(links = links, window = window, browser = browser, basePath = basePath)
    private var current: Int = 0
    private var expected: Int? = null
    private var depth: Int? = null
    private var written: String? = null
    private var isOwed: Boolean = false
    private val pending: MutableStateFlow<Int> = MutableStateFlow(0)
    private val refusals: MutableStateFlow<Int> = MutableStateFlow(0)

    suspend fun run() {
        val events = Channel<HistoryEvent>(Channel.UNLIMITED)
        val stop = browser.listen { marker ->
            pending.update { count -> count + 1 }
            val _ = events.trySend(HistoryEvent.Popped(marker))
        }
        try {
            start()
            coroutineScope {
                val _ = launch { window.pages.stack.collect { _ -> events.send(HistoryEvent.Changed) } }
                val _ = launch { refusals.collectLatest { count -> retry(count = count, events = events) } }
                while (true) handle(nextOf(events))
            }
        } finally {
            stop()
        }
    }

    override fun toString(): String = "BrowserHistory(${window.id}, position=$current)"

    private suspend fun retry(count: Int, events: Channel<HistoryEvent>) {
        if (count == 0) return
        delay(RETRIED_AFTER)
        events.send(HistoryEvent.Retried)
    }

    private suspend fun nextOf(events: Channel<HistoryEvent>): HistoryEvent {
        if (expected == null) return events.receive()
        return withTimeoutOrNull(MOVED_WITHIN) { events.receive() } ?: HistoryEvent.Stalled
    }

    private fun stalled() {
        expected = null
        current = browser.marker ?: current
        fill(current)
        written = browser.location
        settle()
    }

    private suspend fun handle(event: HistoryEvent) {
        when (event) {
            HistoryEvent.Stalled -> {
                stalled()
            }

            HistoryEvent.Changed -> {
                if (!isOwed) reconcile()
            }

            HistoryEvent.Retried -> {
                isOwed = false
                reconcile()
            }

            is HistoryEvent.Popped -> {
                popped(event.marker)
            }
        }
    }

    private suspend fun start() {
        current = browser.marker ?: 0
        fill(current)
        val _ = open()
    }

    private fun reconcile() {
        val stack = window.pages.stack.value
        val top = stack.top
        if (expected != null || top == null || isPending()) return
        if (isShown(stack = stack, top = top)) depth = stack.entries.size
    }

    private fun isShown(stack: BackStack, top: Entry): Boolean {
        val earlier = trail.subList(fromIndex = 0, toIndex = current + 1).lastIndexOf(top.id)
        if (earlier >= 0) return aligned(delta = earlier - current)
        val shown = stack.entries.indexOfLast { entry -> entry.id == trail[current] }
        val isDeeper = depth?.let { previous -> stack.entries.size > previous } == true
        val above = stack.entries.drop(shown + 1).takeIf { shown >= 0 } ?: listOfNotNull(top.takeIf { isDeeper })
        if (above.isEmpty()) trail[current] = top.id
        return above.takeIf { entries -> entries.isNotEmpty() }?.all(::push) ?: rewrite()
    }

    private fun aligned(delta: Int): Boolean = (delta == 0 && rewrite()) || (delta != 0 && traverse(delta))

    private suspend fun popped(marker: Int?) {
        pending.update { count -> count - 1 }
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
                restore(position = before)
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

    private suspend fun arrived() {
        current += 1
        val isOpened = open()
        if (!isOpened) return restore(position = current - 1)
        trim()
        trail += null
        written = null
        settle()
    }

    private suspend fun open(): Boolean {
        if (addresses.isShown) return true
        return links.open(text = addresses.local, target = LinkTarget.Window(window.id)).isSuccess
    }

    private fun settle() {
        val stack = window.pages.stack.value
        trail[current] = stack.top?.id
        depth = stack.entries.size
        val _ = rewrite()
    }

    private fun push(entry: Entry): Boolean {
        val url = addresses.of(entry)
        if (!accepted { browser.push(marker = current + 1, url = url) }) return false
        current += 1
        trim()
        trail += entry.id
        written = url
        return true
    }

    private fun rewrite(): Boolean {
        val url = addresses.current
        if (url == written || isPending()) return true
        val isAccepted = accepted { browser.replace(marker = current, url = url) }
        trail[current] = trail[current].takeIf { isAccepted }
        written = url.takeIf { isAccepted } ?: written
        return isAccepted
    }

    private inline fun accepted(change: () -> Boolean): Boolean {
        val isAccepted = change()
        if (!isAccepted) {
            isOwed = true
            refusals.update { count -> count + 1 }
        }
        return isAccepted
    }

    private fun restore(position: Int) {
        if (isPending()) {
            current = position
            return
        }
        val _ = traverse(delta = position - current)
    }

    private fun traverse(delta: Int): Boolean {
        val before = current
        current += delta
        expected = current
        val isAccepted = accepted { browser.go(delta) }
        if (!isAccepted) {
            current = before
            expected = null
        }
        return isAccepted
    }

    private fun isPending(): Boolean = pending.value > 0

    private fun fill(position: Int) {
        while (trail.size <= position) trail += null
    }

    private fun trim() {
        while (trail.size > current) trail.removeAt(trail.lastIndex)
    }

    private companion object {
        val MOVED_WITHIN: Duration = 2.seconds
        val RETRIED_AFTER: Duration = 1.seconds
    }
}
