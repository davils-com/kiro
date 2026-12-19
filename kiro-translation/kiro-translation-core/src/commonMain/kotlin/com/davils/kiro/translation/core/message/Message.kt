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

package com.davils.kiro.translation.core.message

import com.davils.kiro.translation.core.format.Formats
import com.davils.kiro.translation.core.locale.Language
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.collection.immutableList

/**
 * A message of an application with the values it shows, which becomes a text when it is shown.
 *
 * Because it holds no text, a message can be kept, such as as the title of a window, and follows the language of the
 * user. The translation compiler creates messages; [of] wraps a text that is not translated, such as a file name. Two
 * messages are equal when their ids and their values are.
 *
 * Immutable and thread-safe as long as its values are.
 *
 * @property id the id of the message, such as `shop.cart.items`.
 * @since 1.0.0
 */
public class Message private constructor(
    public val id: String,
    arguments: List<Any>,
    private val render: (Formats) -> String,
) {
    private val arguments: List<Any> = arguments.immutableList()

    /**
     * The text of a message that is the same in every language, as [of] creates it, or `null` for a translated one.
     *
     * @since 1.0.0
     */
    public val literal: String?
        get() {
            val text = this.arguments.firstOrNull()
            return text?.takeIf { id == UNTRANSLATED }?.toString()
        }

    /**
     * Returns the text in a language with the formats of a region.
     *
     * @param formats the language and the region.
     * @return the text.
     * @since 1.0.0
     */
    public fun text(formats: Formats): String = render(formats)

    /**
     * Returns the text in a language.
     *
     * @param language the language.
     * @return the text.
     * @since 1.0.0
     */
    public fun text(language: Language): String = render(Formats(language))

    override fun equals(other: Any?): Boolean = other is Message && id == other.id && arguments == other.arguments

    override fun hashCode(): Int = id.hashCode() * HASH + arguments.hashCode()

    override fun toString(): String = "Message(id=$id, arguments=${arguments.size})"

    /**
     * Creates messages.
     *
     * @since 1.0.0
     */
    public companion object {
        private const val HASH: Int = 31

        private const val UNTRANSLATED: String = "untranslated"

        /**
         * Returns a message that shows the same text in every language, such as the name of a product or a file.
         *
         * @param text the text.
         * @return the message.
         * @since 1.0.0
         */
        public fun of(text: String): Message = Message(id = UNTRANSLATED, arguments = listOf(text)) { text }

        /**
         * Creates a translated message; only generated code calls it.
         *
         * @param id the id.
         * @param arguments the values.
         * @param render writes the text.
         * @return the message.
         * @since 1.0.0
         */
        @DavilsInternal
        public fun translated(id: String, arguments: List<Any>, render: (Formats) -> String): Message =
            Message(id = id, arguments = arguments, render = render)
    }
}
