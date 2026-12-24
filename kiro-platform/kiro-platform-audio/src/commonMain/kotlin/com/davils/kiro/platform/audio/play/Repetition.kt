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

package com.davils.kiro.platform.audio.play

/**
 * What a player does at the end of a sound.
 *
 * @since 1.0.0
 */
public enum class Repetition {
    /**
     * It goes on with the next sound and stops after the last.
     *
     * @since 1.0.0
     */
    Off,

    /**
     * It goes on with the next sound and starts over after the last.
     *
     * @since 1.0.0
     */
    All,

    /**
     * It plays the same sound again.
     *
     * @since 1.0.0
     */
    One,
}
