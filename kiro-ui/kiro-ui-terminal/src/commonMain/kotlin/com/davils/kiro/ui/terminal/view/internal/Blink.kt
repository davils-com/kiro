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

package com.davils.kiro.ui.terminal.view.internal

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import com.davils.kiro.ui.terminal.screen.TerminalScreen
import com.davils.kiro.ui.terminal.view.TerminalViewState
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

private val HALF_TURN = 530.milliseconds

@Composable
internal fun rememberBlink(state: TerminalViewState, isMoving: Boolean): State<Boolean> {
    val off = remember(state) { mutableStateOf(false) }
    val hasBlinking by remember(state) { derivedStateOf { blinks(state.screen) } }
    val place by remember(state) { derivedStateOf { state.screen.cursors.firstOrNull() } }
    val isActive = isMoving && hasBlinking
    LaunchedEffect(key1 = state, key2 = isActive, key3 = place) {
        off.value = false
        while (isActive) {
            delay(HALF_TURN)
            off.value = !off.value
        }
    }
    return off
}

private fun blinks(screen: TerminalScreen): Boolean {
    val hasCursor = screen.cursors.any { cursor -> cursor.isBlinking }
    return hasCursor || screen.lines.any { line -> line.runs.any { run -> run.look.isBlinking } }
}
