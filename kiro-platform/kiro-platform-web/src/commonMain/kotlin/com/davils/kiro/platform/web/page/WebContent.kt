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

package com.davils.kiro.platform.web.page

import com.davils.kiro.platform.web.address.WebAddress

/**
 * What a page shows.
 *
 * @since 1.0.0
 */
public sealed interface WebContent {
    /**
     * A page of the web, if the policy allows its origin.
     *
     * @property address where it is.
     * @since 1.0.0
     */
    public class Page(public val address: WebAddress) : WebContent {
        override fun equals(other: Any?): Boolean = other is Page && address == other.address

        override fun hashCode(): Int = address.hashCode()

        override fun toString(): String = "Page(address=$address)"
    }

    /**
     * A page the application brings along in its `WebResources`.
     *
     * @property path where it is there, such as `index.html`.
     * @since 1.0.0
     */
    public class Resource(public val path: String) : WebContent {
        override fun equals(other: Any?): Boolean = other is Resource && path == other.path

        override fun hashCode(): Int = path.hashCode()

        override fun toString(): String = "Resource(path=$path)"
    }

    /**
     * A text in HTML. It has an origin of its own, so it reaches neither the application nor the files it brings along,
     * and it keeps nothing. Its scripts run unless the policy refuses scripts.
     *
     * @property html the text.
     * @since 1.0.0
     */
    public class Text(public val html: String) : WebContent {
        override fun equals(other: Any?): Boolean = other is Text && html == other.html

        override fun hashCode(): Int = html.hashCode()

        override fun toString(): String = "Text(length=${html.length})"
    }

    /**
     * Reads content.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * Reads the address of a page.
         *
         * @param address the address, such as `https://docs.example.com`.
         * @return the page, or `null` when this is no address.
         * @since 1.0.0
         */
        public fun of(address: String): WebContent? = WebAddress.parse(address)?.let(::Page)
    }
}
