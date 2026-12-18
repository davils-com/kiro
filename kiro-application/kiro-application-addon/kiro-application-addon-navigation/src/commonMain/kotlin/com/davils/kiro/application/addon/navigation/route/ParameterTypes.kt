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

import com.davils.kiro.application.addon.navigation.Limits
import com.davils.kiro.application.addon.navigation.internal.Names
import com.davils.kiro.application.addon.navigation.route.internal.ValueType
import com.davils.kiro.application.addon.navigation.route.internal.boundedText
import com.davils.kiro.application.addon.navigation.route.internal.canonicalBoolean
import com.davils.kiro.application.addon.navigation.route.internal.canonicalInt
import com.davils.kiro.application.addon.navigation.route.internal.canonicalLong
import com.davils.kiro.application.addon.navigation.route.internal.canonicalUuid
import kotlin.reflect.KClass
import com.davils.kore.core.identity.Uuid as KoreUuid

/**
 * The common types of parameters. Each reads only the one text it writes for a value, so a link has exactly one
 * spelling for it: `7`, never `+7` or `07`.
 *
 * @since 1.0.0
 */
public object ParameterTypes {
    /**
     * Any text of at most [Limits.MAX_PARAMETER_LENGTH] characters, as it is.
     *
     * @since 1.0.0
     */
    public val Text: ParameterType<String> = text(maxLength = Limits.MAX_PARAMETER_LENGTH)

    /**
     * An [kotlin.Int] in its decimal form, with a minus sign when negative and without leading zeros.
     *
     * @since 1.0.0
     */
    public val Int: ParameterType<kotlin.Int> = ValueType(
        name = "int",
        valueClass = kotlin.Int::class,
        encoder = { value -> value.toString() },
        decoder = ::canonicalInt,
    )

    /**
     * A [kotlin.Long] in its decimal form, with a minus sign when negative and without leading zeros.
     *
     * @since 1.0.0
     */
    public val Long: ParameterType<kotlin.Long> = ValueType(
        name = "long",
        valueClass = kotlin.Long::class,
        encoder = { value -> value.toString() },
        decoder = ::canonicalLong,
    )

    /**
     * A [kotlin.Boolean] as `true` or `false`.
     *
     * @since 1.0.0
     */
    public val Boolean: ParameterType<kotlin.Boolean> = ValueType(
        name = "boolean",
        valueClass = kotlin.Boolean::class,
        encoder = { value -> value.toString() },
        decoder = ::canonicalBoolean,
    )

    /**
     * A [com.davils.kore.core.identity.Uuid] of Kore in its canonical form: 36 characters, lower case, with dashes.
     *
     * @since 1.0.0
     */
    public val Uuid: ParameterType<KoreUuid> = ValueType(
        name = "uuid",
        valueClass = KoreUuid::class,
        encoder = { value -> value.toString() },
        decoder = ::canonicalUuid,
    )

    /**
     * Returns the type of a text of at most [maxLength] characters; a longer value is neither written nor read.
     *
     * @param maxLength the longest text, from 1 to [Limits.MAX_PARAMETER_LENGTH].
     * @return the type.
     * @throws IllegalArgumentException if [maxLength] lies outside its range.
     * @since 1.0.0
     */
    public fun text(maxLength: kotlin.Int): ParameterType<String> {
        require(maxLength in 1..Limits.MAX_PARAMETER_LENGTH) {
            "The longest text of a parameter lies between 1 and ${Limits.MAX_PARAMETER_LENGTH}, but was $maxLength"
        }
        return ValueType(
            name = "text",
            valueClass = String::class,
            encoder = { value -> boundedText(value, maxLength) },
            decoder = { text -> boundedText(text, maxLength) },
        )
    }

    /**
     * Returns the type of the constants of the enum [E], written by their [Enum.name], case included.
     *
     * @param E the enum.
     * @return the type.
     * @since 1.0.0
     */
    public inline fun <reified E : Enum<E>> enum(): ParameterType<E> =
        enumType(type = E::class, constants = enumValues<E>().asList())

    /**
     * Returns a type of the application that writes a value with [encode] and reads it with [decode].
     *
     * Both functions must be pure and thread-safe, and [decode] must refuse every text [encode] does not write for
     * some value; both run contained, so an exception counts as a refusal.
     *
     * @param T the type of the value.
     * @param name the name of the type, a name in lower case of at most [Limits.MAX_NAME_LENGTH] characters, shown
     *   in a `toString` instead of a value.
     * @param encode writes a value, or returns `null` if it cannot be written.
     * @param decode reads a value, or returns `null` if the text is no text [encode] writes.
     * @return the type.
     * @throws IllegalArgumentException if [name] breaks its rule.
     * @since 1.0.0
     */
    public inline fun <reified T : Any> custom(
        name: String,
        noinline encode: (value: T) -> String?,
        noinline decode: (text: String) -> T?,
    ): ParameterType<T> = customType(name = name, type = T::class, encode = encode, decode = decode)

    @PublishedApi
    internal fun <E : Enum<E>> enumType(type: KClass<E>, constants: List<E>): ParameterType<E> {
        val byName = constants.associateBy { constant -> constant.name }
        return ValueType(
            name = "enum",
            valueClass = type,
            encoder = { value -> value.name },
            decoder = { text -> byName[text] },
        )
    }

    @PublishedApi
    internal fun <T : Any> customType(
        name: String,
        type: KClass<T>,
        encode: (T) -> String?,
        decode: (String) -> T?,
    ): ParameterType<T> {
        val _ = Names.PARAMETER.requireValid(text = name, kind = "name of a parameter type")
        return ValueType(name = name, valueClass = type, encoder = encode, decoder = decode)
    }
}
