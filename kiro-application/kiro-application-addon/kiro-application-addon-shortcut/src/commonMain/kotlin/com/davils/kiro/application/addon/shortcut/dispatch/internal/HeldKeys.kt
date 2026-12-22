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

package com.davils.kiro.application.addon.shortcut.dispatch.internal

import androidx.compose.ui.input.key.Key
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.TimeMark
import kotlin.time.TimeSource

internal class HeldKeys(private val time: TimeSource) {
    private val held: MutableMap<Key, TimeMark> = mutableMapOf()

    fun press(key: Key): Boolean {
        val before = held[key]
        held[key] = time.markNow()
        return before != null && before.elapsedNow() < LOST_AFTER
    }

    fun release(key: Key) {
        held -= key
    }

    fun clear() {
        held.clear()
    }

    override fun toString(): String = "HeldKeys(${held.size})"

    private companion object {
        val LOST_AFTER: Duration = 2_500.milliseconds
    }
}
