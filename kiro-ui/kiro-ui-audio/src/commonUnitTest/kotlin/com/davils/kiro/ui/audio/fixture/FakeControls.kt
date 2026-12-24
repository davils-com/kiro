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

package com.davils.kiro.ui.audio.fixture

import com.davils.kiro.platform.audio.session.MediaCommand
import com.davils.kiro.platform.audio.session.MediaControls
import com.davils.kiro.platform.audio.session.SessionApp
import com.davils.kiro.platform.audio.session.SessionState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

internal class FakeControls : MediaControls {
    val shown: MutableStateFlow<SessionState?> = MutableStateFlow(null)
    val listener: MutableStateFlow<((MediaCommand) -> Unit)?> = MutableStateFlow(null)

    fun press(command: MediaCommand) {
        listener.value?.invoke(command)
    }

    override suspend fun present(
        app: SessionApp,
        states: Flow<SessionState>,
        onCommand: (MediaCommand) -> Unit,
    ): Boolean {
        listener.value = onCommand
        try {
            states.collect { state -> shown.value = state }
        } finally {
            listener.value = null
        }
        return true
    }
}
