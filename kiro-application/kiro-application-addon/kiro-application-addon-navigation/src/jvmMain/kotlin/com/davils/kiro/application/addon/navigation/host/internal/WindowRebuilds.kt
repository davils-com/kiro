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

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.window.LocalWindowExceptionHandlerFactory
import androidx.compose.ui.window.WindowExceptionHandler
import androidx.compose.ui.window.WindowExceptionHandlerFactory
import com.davils.kiro.application.addon.navigation.host.WindowRecovery
import kotlin.time.ComparableTimeMark
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds
import kotlin.time.TimeSource

internal const val MOST_REBUILDS: Int = 3

@OptIn(ExperimentalComposeUiApi::class)
internal class WindowRebuilds(
    private val most: Int = MOST_REBUILDS,
    private val time: TimeSource.WithComparableMarks = TimeSource.Monotonic,
) {
    private val rebuilt: ArrayDeque<ComparableTimeMark> = ArrayDeque()

    var generation: Int by mutableIntStateOf(0)
        private set

    @Composable
    fun Rebuilt(onFailure: (Throwable) -> WindowRecovery, content: @Composable () -> Unit) {
        val default = LocalWindowExceptionHandlerFactory.current
        val decide by rememberUpdatedState(onFailure)
        val generation = generation
        val handlers = remember(this, generation, default) {
            WindowExceptionHandlerFactory { window ->
                WindowExceptionHandler { failure ->
                    val isTaken = isTaken(generation) { decide(failure) }
                    if (!isTaken) default.exceptionHandler(window).onException(failure)
                }
            }
        }
        key(generation) {
            CompositionLocalProvider(LocalWindowExceptionHandlerFactory provides handlers, content = content)
        }
    }

    fun isTaken(generation: Int, recovery: () -> WindowRecovery): Boolean =
        generation != this.generation || isRebuilt(recovery)

    private fun isRebuilt(recovery: () -> WindowRecovery): Boolean {
        val decided = runCatching(recovery).getOrDefault(WindowRecovery.Fail)
        rebuilt.removeAll { mark -> mark.elapsedNow() > PERIOD }
        val isTaken = decided == WindowRecovery.Rebuild && rebuilt.size < most
        if (isTaken) {
            rebuilt += time.markNow()
            generation += 1
        }
        return isTaken
    }

    private companion object {
        val PERIOD: Duration = 10.seconds
    }
}
