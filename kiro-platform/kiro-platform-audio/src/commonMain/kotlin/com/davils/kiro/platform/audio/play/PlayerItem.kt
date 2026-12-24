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

import com.davils.kiro.platform.audio.source.MediaSource

/**
 * One sound in the queue of a player.
 *
 * @property id what the application calls the sound. Two items are equal when their identifiers are.
 * @property source where its bytes come from.
 * @since 1.0.0
 */
public class PlayerItem(public val id: String, public val source: MediaSource) {
    override fun equals(other: Any?): Boolean = other is PlayerItem && id == other.id

    override fun hashCode(): Int = id.hashCode()

    override fun toString(): String = "PlayerItem(id=$id)"
}
