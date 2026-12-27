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

package com.davils.kiro.ui.ai.promptinput

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalViewConfiguration
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

@Stable
internal class PromptLock {
    private val held: MutableSet<Key> = mutableSetOf()

    private var locked: List<Any?>? = null

    var last: List<Any?>? = null
        private set

    var sends: Int by mutableIntStateOf(0)
        private set

    fun isFirst(event: KeyEvent): Boolean {
        val isDown = event.type == KeyEventType.KeyDown
        if (event.type == KeyEventType.KeyUp) held -= event.key
        return isDown && held.add(event.key)
    }

    fun loosen() {
        held.clear()
    }

    fun send(content: List<Any?>, action: () -> Unit) {
        if (content == locked) return
        locked = content
        last = content
        sends += 1
        action()
    }

    fun open() {
        locked = null
    }
}

@Composable
internal fun rememberPromptLock(): PromptLock {
    val lock = remember { PromptLock() }
    val pause = LocalViewConfiguration.current.doubleTapTimeoutMillis.milliseconds
    LaunchedEffect(key1 = lock, key2 = lock.sends) {
        delay(pause)
        lock.open()
    }
    return lock
}
