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
import com.davils.kiro.platform.web.address.WebOrigin

/**
 * Something that happened in a page and that only the application can deal with.
 *
 * @since 1.0.0
 */
public sealed interface WebEvent {
    /**
     * The policy kept the page from opening an address. An application that wants to open it in the browser of the
     * person does so only when [isPersonal], and shows the address first when the page is a foreign one.
     *
     * @property address the address as the page wrote it, which can be anything, such as `mailto:office@example.com`.
     * @property isPersonal whether a person clicked or pressed a key for it.
     * @property origin the page that wanted it, or `null` when it has no origin or the engine does not tell it. On
     *   Linux and Windows it does not while the page has a frame of another origin.
     * @since 1.0.0
     */
    public class Blocked(
        public val address: String,
        public val isPersonal: Boolean,
        public val origin: WebOrigin? = null,
    ) : WebEvent {
        override fun equals(other: Any?): Boolean = other is Blocked && values() == other.values()

        override fun hashCode(): Int = values().hashCode()

        override fun toString(): String =
            "Blocked(address=$address, isPersonal=$isPersonal, origin=${origin ?: "none"})"

        private fun values(): List<Any?> = listOf(address, isPersonal, origin)
    }

    /**
     * A person followed a link that opens a window of its own, to an address the policy allows. No window opened.
     *
     * @property address where the link leads.
     * @since 1.0.0
     */
    public class WindowRequested(public val address: WebAddress) : WebEvent {
        override fun equals(other: Any?): Boolean = other is WindowRequested && address == other.address

        override fun hashCode(): Int = address.hashCode()

        override fun toString(): String = "WindowRequested(address=$address)"
    }

    /**
     * A page offers a file from an origin the policy allows. Nothing was stored.
     *
     * @property address where the file is.
     * @property name the name the page suggests, without a path. It says nothing about what the file is.
     * @since 1.0.0
     */
    public class DownloadRequested(public val address: WebAddress, public val name: String) : WebEvent {
        override fun equals(other: Any?): Boolean =
            other is DownloadRequested && address == other.address && name == other.name

        override fun hashCode(): Int = listOf(address, name).hashCode()

        override fun toString(): String = "DownloadRequested(address=$address, name=$name)"
    }

    /**
     * A page has been loaded.
     *
     * @property address where it is.
     * @since 1.0.0
     */
    public class Loaded(public val address: WebAddress) : WebEvent {
        override fun equals(other: Any?): Boolean = other is Loaded && address == other.address

        override fun hashCode(): Int = address.hashCode()

        override fun toString(): String = "Loaded(address=$address)"
    }
}
