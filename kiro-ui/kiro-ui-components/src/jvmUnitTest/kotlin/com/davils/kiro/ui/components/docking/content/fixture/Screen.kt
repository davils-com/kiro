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
package com.davils.kiro.ui.components.docking.content.fixture

import androidx.compose.runtime.BroadcastFrameClock
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Composition
import androidx.compose.runtime.Recomposer
import androidx.compose.runtime.snapshots.Snapshot
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runCurrent

@OptIn(ExperimentalCoroutinesApi::class)
internal class Screen(private val scope: TestScope, content: @Composable () -> Unit) {
    private val clock: BroadcastFrameClock = BroadcastFrameClock()
    private val recomposer: Recomposer = Recomposer(scope.coroutineContext + clock)
    private val composition: Composition = Composition(NoNodes(), recomposer)

    init {
        scope.launch(clock) { recomposer.runRecomposeAndApplyChanges() }
        composition.setContent(content)
        scope.runCurrent()
    }

    fun draw() {
        Snapshot.sendApplyNotifications()
        scope.runCurrent()
        clock.sendFrame(0L)
    }

    fun settle() {
        repeat(FRAMES) {
            draw()
            scope.runCurrent()
        }
    }

    fun close() {
        composition.dispose()
        recomposer.cancel()
        scope.runCurrent()
    }

    private companion object {
        const val FRAMES: Int = 4
    }
}
