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

package com.davils.kiro.ui.window.notification.linux.internal

private const val MAX_EARLY: Int = 32

internal class SentBubbles {
    private val lock: Any = Any()
    private val bubbles: MutableMap<String, SentBubble> = mutableMapOf()
    private val early: ArrayDeque<BubbleSignal> = ArrayDeque()

    fun numberOf(id: String): Int? = synchronized(lock) { bubbles[id]?.number }

    fun keep(id: String, bubble: SentBubble): List<BubbleSignal> = synchronized(lock) {
        bubbles[id] = bubble
        val own = early.filter { signal -> isFrom(bubble, signal) }
        early.removeAll(own)
        own
    }

    fun expect(signal: BubbleSignal): Boolean = synchronized(lock) {
        val isKnown = bubbles.values.any { bubble -> isFrom(bubble, signal) }
        if (!isKnown) {
            if (early.size == MAX_EARLY) early.removeFirst()
            early.addLast(signal)
        }
        isKnown
    }

    fun find(signal: BubbleSignal): Pair<String, SentBubble>? = synchronized(lock) {
        val found = bubbles.entries.firstOrNull { [_, bubble] -> isFrom(bubble, signal) }
        found?.toPair()
    }

    fun remove(id: String): SentBubble? = synchronized(lock) { bubbles.remove(id) }

    fun remove(id: String, bubble: SentBubble): Boolean = synchronized(lock) { bubbles.remove(id, bubble) }

    fun clear(): List<String> = synchronized(lock) {
        val ids = bubbles.keys.toList()
        bubbles.clear()
        early.clear()
        ids
    }

    override fun toString(): String = "SentBubbles"
}

private fun isFrom(bubble: SentBubble, signal: BubbleSignal): Boolean =
    bubble.number == signal.number && bubble.owner == signal.owner
