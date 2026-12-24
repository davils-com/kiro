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

private const val NAME_LIMIT: Int = 100

/**
 * The application as the operating system names it beside what it plays.
 *
 * @property id a short name for machines, made of Latin letters, digits and underscores, starting with a letter.
 * @property name the name people read.
 * @throws IllegalArgumentException if [id] is not such a name, or [name] is blank or longer than 100 characters.
 * @since 1.0.0
 */
public class SessionApp(public val id: String, public val name: String) {
    init {
        val isPlain = id.all { character -> character in 'a'..'z' || character in 'A'..'Z' || isJoint(character) }
        require(isPlain && id.length in 1..NAME_LIMIT && !isJoint(id.first())) { "'$id' names no application" }
        require(name.isNotBlank() && name.length <= NAME_LIMIT) { "An application needs a name people can read" }
    }

    override fun equals(other: Any?): Boolean = other is SessionApp && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "SessionApp(id=$id, name=$name)"

    private fun values(): List<Any?> = listOf(id, name)

    private fun isJoint(character: Char): Boolean = character in '0'..'9' || character == '_'
}
