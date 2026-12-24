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
 * Whether a player makes all sounds equally loud by what their files say about it.
 *
 * @since 1.0.0
 */
public enum class Loudness {
    /**
     * Every sound is as loud as its file.
     *
     * @since 1.0.0
     */
    Original,

    /**
     * Every sound is as loud as every other.
     *
     * @since 1.0.0
     */
    Track,

    /**
     * Every album is as loud as every other, and a quiet piece in it stays quiet.
     *
     * @since 1.0.0
     */
    Album,
}
