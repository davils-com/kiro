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

package com.davils.kiro.platform.audio.session

import kotlinx.coroutines.flow.Flow

/**
 * The place where an operating system shows what plays and passes on its media keys.
 *
 * @since 1.0.0
 */
public interface MediaControls {
    /**
     * Shows a player for as long as its states are collected, and takes it down afterwards. When the place goes away
     * meanwhile, such as with the connection to a session bus, the player is shown again as soon as the place is back.
     *
     * @param app the application that plays.
     * @param states where the player is. Small steps of the position are not passed on, so every one may be sent.
     * @param onCommand called with what someone asks for, from any thread.
     * @return `false` when there is no such place here, `true` after [states] ended or the place
     *   stayed away for good.
     * @since 1.0.0
     */
    public suspend fun present(app: SessionApp, states: Flow<SessionState>, onCommand: (MediaCommand) -> Unit): Boolean
}
