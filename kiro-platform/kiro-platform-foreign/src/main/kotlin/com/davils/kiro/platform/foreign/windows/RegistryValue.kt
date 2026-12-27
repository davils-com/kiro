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

@file:OptIn(DavilsInternal::class)

package com.davils.kiro.platform.foreign.windows

import com.davils.kore.core.annotation.DavilsInternal

/**
 * A value of the registry of Windows. Its `toString` names its kind and its size, never its content.
 *
 * @since 1.0.0
 */
@DavilsInternal
public sealed interface RegistryValue {
    /**
     * A text, `REG_SZ`, or a text with variables that Windows expanded, `REG_EXPAND_SZ`, when it was read.
     *
     * @property value the text, without a null character.
     * @constructor Holds the text.
     * @since 1.0.0
     */
    public class Text(public val value: String) : RegistryValue {
        /**
         * Compares the texts.
         *
         * @param other the other value.
         * @return whether both hold the same text.
         * @since 1.0.0
         */
        override fun equals(other: Any?): Boolean = other is Text && other.value == value

        /**
         * Hashes the text.
         *
         * @return the hash.
         * @since 1.0.0
         */
        override fun hashCode(): Int = value.hashCode()

        /**
         * Names the kind and the length.
         *
         * @return the value as text.
         * @since 1.0.0
         */
        override fun toString(): String = "Text(length=${value.length})"
    }

    /**
     * An integer of 32 bits, `REG_DWORD`.
     *
     * @property value the integer.
     * @constructor Holds the integer.
     * @since 1.0.0
     */
    public class Number(public val value: Int) : RegistryValue {
        /**
         * Compares the integers.
         *
         * @param other the other value.
         * @return whether both hold the same integer.
         * @since 1.0.0
         */
        override fun equals(other: Any?): Boolean = other is Number && other.value == value

        /**
         * Hashes the integer.
         *
         * @return the hash.
         * @since 1.0.0
         */
        override fun hashCode(): Int = value

        /**
         * Names the kind only.
         *
         * @return the value as text.
         * @since 1.0.0
         */
        override fun toString(): String = "Number"
    }

    /**
     * Bytes, `REG_BINARY`.
     *
     * @param bytes the bytes, copied.
     * @constructor Holds a copy of the bytes.
     * @since 1.0.0
     */
    public class Binary(bytes: ByteArray) : RegistryValue {
        private val content: ByteArray = bytes.copyOf()

        /**
         * A copy of the bytes.
         *
         * @since 1.0.0
         */
        public val bytes: ByteArray get() = content.copyOf()

        /**
         * Compares the bytes.
         *
         * @param other the other value.
         * @return whether both hold the same bytes.
         * @since 1.0.0
         */
        override fun equals(other: Any?): Boolean = other is Binary && other.content.contentEquals(content)

        /**
         * Hashes the bytes.
         *
         * @return the hash.
         * @since 1.0.0
         */
        override fun hashCode(): Int = content.contentHashCode()

        /**
         * Names the kind and the size.
         *
         * @return the value as text.
         * @since 1.0.0
         */
        override fun toString(): String = "Binary(size=${content.size})"
    }

    /**
     * A value that is there but that no binding of Kiro writes: it is of another kind, larger than
     * [RegistryFormat.MAX_DATA], or its bytes do not fit its kind. It can be read and never written.
     *
     * @since 1.0.0
     */
    public object Unreadable : RegistryValue {
        /**
         * Names the kind only.
         *
         * @return the value as text.
         * @since 1.0.0
         */
        override fun toString(): String = "Unreadable"
    }
}
