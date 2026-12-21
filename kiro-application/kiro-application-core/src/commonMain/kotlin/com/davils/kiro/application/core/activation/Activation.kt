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

package com.davils.kiro.application.core.activation

import com.davils.katalog.files.FilePath

/**
 * A reason for an application to act: its own start, a later start that handed over to it, the operating system or
 * the autostart at login, with the arguments, files and links that came with it.
 *
 * An activation may come from another process, so it is bounded by [Limits] when it is made: no more arguments, files
 * and links than allowed, no argument or link longer than allowed, files only as absolute paths, links and the token
 * without control characters. What the links and files mean, and whether the application allows them, is for the
 * [ActivationHandler] to check. The values never appear in [toString], only their counts.
 *
 * Immutable and thread-safe; the lists are copied.
 *
 * @property source where the activation came from.
 * @param arguments the arguments as given, without the executable.
 * @param files the files to open.
 * @param links the links to open, such as `myapp://servers/3`.
 * @property token the activation token of the desktop that started it, such as `XDG_ACTIVATION_TOKEN`, which lets
 *   the application bring its window to the front; opaque and never logged.
 * @constructor Describes the activation.
 * @throws IllegalArgumentException if a value is out of [Limits], a file is not absolute or a link or the token holds
 *   a control character.
 * @since 1.0.0
 */
public class Activation(
    public val source: ActivationSource,
    arguments: List<String> = emptyList(),
    files: List<FilePath> = emptyList(),
    links: List<String> = emptyList(),
    public val token: String? = null,
) {
    /**
     * The arguments as given, without the executable.
     *
     * @since 1.0.0
     */
    public val arguments: List<String> = arguments.toList()

    /**
     * The files to open, as absolute paths.
     *
     * @since 1.0.0
     */
    public val files: List<FilePath> = files.toList()

    /**
     * The links to open.
     *
     * @since 1.0.0
     */
    public val links: List<String> = links.toList()

    private val facts: List<Any?> get() = listOf(source, this.arguments, this.files, this.links, token)

    init {
        require(Limits.isBounded(this.arguments)) { UNBOUNDED_ARGUMENTS }
        require(this.files.size <= Limits.MAX_FILES) { TOO_MANY_FILES }
        require(this.files.all { file -> file.isAbsolute }) { RELATIVE_FILE }
        require(this.links.size <= Limits.MAX_LINKS) { TOO_MANY_LINKS }
        require(this.links.all { link -> isLink(link) }) { BAD_LINK }
        require(token == null || isToken(token)) { BAD_TOKEN }
    }

    /**
     * Compares the values.
     *
     * @param other the other value.
     * @return whether [other] is the same activation.
     * @since 1.0.0
     */
    override fun equals(other: Any?): Boolean = other is Activation && facts == other.facts

    /**
     * Hashes the values.
     *
     * @return the hash.
     * @since 1.0.0
     */
    override fun hashCode(): Int = facts.hashCode()

    /**
     * Shows the source and how many arguments, files and links came, never the values.
     *
     * @return the activation without its values.
     * @since 1.0.0
     */
    override fun toString(): String =
        "Activation($source, arguments=${this.arguments.size}, files=${this.files.size}, links=${this.links.size})"

    private companion object {
        const val FIRST_PRINTABLE: Char = ' '
        const val DELETE: Char = '\u007F'
        const val UNBOUNDED_ARGUMENTS: String = "An activation carries at most ${Limits.MAX_ARGUMENTS} arguments " +
            "of at most ${Limits.MAX_ARGUMENT_LENGTH} characters each"
        const val TOO_MANY_FILES: String = "An activation carries at most ${Limits.MAX_FILES} files"
        const val RELATIVE_FILE: String = "The files of an activation are absolute paths"
        const val TOO_MANY_LINKS: String = "An activation carries at most ${Limits.MAX_LINKS} links"
        const val BAD_LINK: String =
            "A link of an activation has 1 to ${Limits.MAX_LINK_LENGTH} characters and no control character"
        const val BAD_TOKEN: String =
            "The token of an activation has 1 to ${Limits.MAX_TOKEN_LENGTH} characters and no control character"

        fun isLink(link: String): Boolean = link.length in 1..Limits.MAX_LINK_LENGTH && isPrintable(link)

        fun isToken(token: String): Boolean = token.length in 1..Limits.MAX_TOKEN_LENGTH && isPrintable(token)

        fun isPrintable(text: String): Boolean =
            text.none { character -> character < FIRST_PRINTABLE || character == DELETE }
    }
}
