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

package com.davils.kiro.ui.transfer.content

import com.davils.kiro.ui.transfer.Limits
import kotlin.reflect.KClass

/**
 * The key of an object that an application hands from one of its places to another, such as the task that is dragged
 * from one window into the next.
 *
 * The object is handed over as it is. It is never written as bytes, so no other program sees it, and none can forge
 * one.
 *
 * Immutable. Two keys are equal when their names and their types are.
 *
 * @param T the type of the object.
 * @property name the name of the key, unique in the application.
 * @property type the class of the object.
 * @throws IllegalArgumentException if [name] is blank or longer than [Limits.MAX_KEY_LENGTH].
 * @since 1.0.0
 */
public class TransferKey<T : Any>(public val name: String, public val type: KClass<T>) {
    init {
        val isValid = name.isNotBlank() && name.length <= Limits.MAX_KEY_LENGTH
        require(isValid) { "The name of a key must not be blank nor longer than ${Limits.MAX_KEY_LENGTH} characters." }
    }

    override fun equals(other: Any?): Boolean = other is TransferKey<*> && name == other.name && type == other.type

    override fun hashCode(): Int = listOf(name, type).hashCode()

    override fun toString(): String = "TransferKey($name)"
}

/**
 * Creates the key of an object of the type [T].
 *
 * @param T the type of the object.
 * @param name the name of the key, unique in the application.
 * @return the key.
 * @throws IllegalArgumentException if [name] is blank or longer than [Limits.MAX_KEY_LENGTH].
 * @since 1.0.0
 */
public inline fun <reified T : Any> transferKey(name: String): TransferKey<T> =
    TransferKey(name = name, type = T::class)
