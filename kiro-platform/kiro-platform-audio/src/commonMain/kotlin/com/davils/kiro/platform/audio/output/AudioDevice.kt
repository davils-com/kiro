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

package com.davils.kiro.platform.audio.output

/**
 * Something that makes a sound heard, such as loudspeakers or headphones.
 *
 * @property id what the operating system calls the device. It stays the same as long as the device exists.
 * @property name the name a person knows.
 * @property isDefault whether the operating system plays through it unless told otherwise.
 * @since 1.0.0
 */
public class AudioDevice(public val id: String, public val name: String, public val isDefault: Boolean = false) {
    /**
     * Returns a copy of this [AudioDevice] with the given values replaced and every other value kept.
     *
     * @param id the new value of [id].
     * @param name the new value of [name].
     * @param isDefault the new value of [isDefault].
     * @return the copy.
     * @since 1.0.0
     */
    public fun copy(id: String = this.id, name: String = this.name, isDefault: Boolean = this.isDefault): AudioDevice =
        AudioDevice(id = id, name = name, isDefault = isDefault)

    override fun equals(other: Any?): Boolean = other is AudioDevice && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "AudioDevice(id=$id, name=$name, isDefault=$isDefault)"

    private fun values(): List<Any?> = listOf(id, name, isDefault)
}
