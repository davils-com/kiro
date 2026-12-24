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

package com.davils.kiro.platform.audio

/**
 * Why and where a sound cannot be read.
 *
 * @property reason the reason.
 * @property position the byte of the source at which the reader stopped.
 * @since 1.0.0
 */
public class AudioFailure(public val reason: AudioFailureReason, public val position: Long = 0L) {
    override fun equals(other: Any?): Boolean = other is AudioFailure && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "AudioFailure(reason=$reason, position=$position)"

    private fun values(): List<Any?> = listOf(reason, position)
}
