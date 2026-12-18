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

package com.davils.kiro.application.addon.navigation.route

import kotlin.reflect.KClass

/**
 * How the value of a parameter is written to a link and read from it, strictly: every value has exactly one text.
 *
 * [ParameterTypes] holds the common types. An implementation of the application must be pure and thread-safe and
 * must refuse every text it would not write itself, such as `+1` or `007` for a number; the navigation runs it
 * contained, so an exception counts as a refusal. The text it reads was percent-decoded and checked against
 * [com.davils.kiro.application.addon.navigation.Limits.MAX_PARAMETER_LENGTH] already, but may otherwise come from an
 * attacker.
 *
 * @param T the type of the value.
 * @since 1.0.0
 */
public interface ParameterType<T : Any> {
    /**
     * The name of the type, shown in a `toString` instead of a value.
     *
     * @since 1.0.0
     */
    public val name: String

    /**
     * The class every value of this type is checked against.
     *
     * @since 1.0.0
     */
    public val valueClass: KClass<T>

    /**
     * Writes [value] as text.
     *
     * @param value the value.
     * @return the text, or `null` if the value cannot be written, such as a text longer than the type allows.
     * @since 1.0.0
     */
    public fun encode(value: T): String?

    /**
     * Reads a value from [text].
     *
     * @param text the decoded text of a link.
     * @return the value, or `null` if [text] is no text this type writes.
     * @since 1.0.0
     */
    public fun decode(text: String): T?
}
