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

package com.davils.kiro.platform.web.policy

/**
 * Where a page keeps cookies and data.
 *
 * In a browser they belong to the browser. A [Temporary] page is kept apart from them where the browser knows frames
 * without credentials, as Chromium does; in every other browser a profile has no effect.
 *
 * @since 1.0.0
 */
public sealed interface WebProfile {
    /**
     * In memory, for as long as the page is open.
     *
     * @since 1.0.0
     */
    public data object Temporary : WebProfile

    /**
     * In a store of the engine that stays, apart from every other name and every other application. The engine keeps it
     * in the data of the user, and Kiro does not encrypt it.
     *
     * On macOS any number of pages can use a name at the same time, on Windows those of one process with the same
     * policy, and on Linux one. Another one ends in `WebFailureReason.Unsupported`, and so does every one on a macOS
     * before version 14, which has no such stores.
     *
     * An application is known by the program `jpackage` made of it. One that was not made that way is known by where
     * its jar or its main class lies: when that moves or gets another name, the application starts with an empty store,
     * and the old one stays on the disk. Where nothing tells it apart, a stored profile ends in
     * `WebFailureReason.Unsupported`. On Linux and Windows a folder that cannot be made or written ends in
     * `WebFailureReason.NotLoaded`, whose detail says why.
     *
     * @property name the name of the store, made of Latin letters in lower case, digits and hyphens.
     * @throws IllegalArgumentException if [name] is not such a name of at most 64 characters.
     * @since 1.0.0
     */
    public class Stored(public val name: String) : WebProfile {
        init {
            val isPlain = name.all { character -> character in 'a'..'z' || character in '0'..'9' || character == '-' }
            require(isPlain && name.length in 1..LONGEST) { "'$name' names no profile" }
        }

        override fun equals(other: Any?): Boolean = other is Stored && name == other.name

        override fun hashCode(): Int = name.hashCode()

        override fun toString(): String = "Stored(name=$name)"

        private companion object {
            const val LONGEST: Int = 64
        }
    }
}
