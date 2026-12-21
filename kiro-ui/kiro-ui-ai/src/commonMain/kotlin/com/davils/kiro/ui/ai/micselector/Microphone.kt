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

package com.davils.kiro.ui.ai.micselector

import androidx.compose.runtime.Immutable

/**
 * A microphone the caller found on the device, as a [MicSelector] offers it.
 *
 * @property id the identifier of the microphone, as the platform names it.
 * @property name the name of the microphone that people read.
 * @property isDefault whether the system uses this microphone unless another is picked.
 * @since 1.0.0
 */
@Immutable
public class Microphone(
    public val id: String,
    public val name: String,
    public val isDefault: Boolean = false,
) {
    /**
     * Returns a copy of this [Microphone] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(id: String = this.id, name: String = this.name, isDefault: Boolean = this.isDefault): Microphone =
        Microphone(id = id, name = name, isDefault = isDefault)

    override fun equals(other: Any?): Boolean = other is Microphone && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "Microphone(" +
        "id=$id, " +
        "name=$name, " +
        "isDefault=$isDefault)"

    private fun values(): List<Any?> = listOf(
        id,
        name,
        isDefault,
    )
}
