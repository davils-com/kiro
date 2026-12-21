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

package com.davils.kiro.ui.ai.speechinput

/**
 * The state of a [SpeechInput], as the caller reports it.
 *
 * @since 1.0.0
 */
public enum class SpeechInputState {
    /**
     * The input does not listen; a press asks to start.
     *
     * @since 1.0.0
     */
    Idle,

    /**
     * The input listens; a press asks to stop.
     *
     * @since 1.0.0
     */
    Listening,

    /**
     * The caller processes what was said; the button waits until it is done.
     *
     * @since 1.0.0
     */
    Processing,
}
