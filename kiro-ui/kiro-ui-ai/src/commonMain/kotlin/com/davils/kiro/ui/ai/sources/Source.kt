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

package com.davils.kiro.ui.ai.sources

import androidx.compose.runtime.Immutable

/**
 * A source an assistant used for an answer, such as a page of the web or a document.
 *
 * @property title the title of the source.
 * @property address the address of the source, such as the address of a page.
 * @property description a short description of the source, or an empty text.
 * @property quote the passage of the source that the answer relies on, or an empty text.
 * @since 1.0.0
 */
@Immutable
public class Source(
    public val title: String,
    public val address: String,
    public val description: String = "",
    public val quote: String = "",
) {
    /**
     * Returns a copy of this [Source] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        title: String = this.title,
        address: String = this.address,
        description: String = this.description,
        quote: String = this.quote,
    ): Source = Source(
        title = title,
        address = address,
        description = description,
        quote = quote,
    )

    override fun equals(other: Any?): Boolean = other is Source && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "Source(" +
        "title=$title, " +
        "address=$address, " +
        "description=$description, " +
        "quote=$quote)"

    private fun values(): List<Any?> = listOf(
        title,
        address,
        description,
        quote,
    )
}
