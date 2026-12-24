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

package com.davils.kiro.platform.web.resource

import com.davils.kiro.platform.web.resource.internal.MediaTypes
import kotlinx.io.bytestring.ByteString

/**
 * A file the application brings along for its pages.
 *
 * @property bytes the content.
 * @property mediaType what it is, such as `text/html;charset=utf-8`. Browsers do not guess it.
 * @throws IllegalArgumentException if [mediaType] is empty or holds a line break or a letter outside of ASCII.
 * @since 1.0.0
 */
public class WebResource(public val bytes: ByteString, public val mediaType: String) {
    init {
        require(mediaType.isNotEmpty() && mediaType.all { character -> character in ' '..'~' }) {
            "This is no media type"
        }
    }

    override fun equals(other: Any?): Boolean =
        other is WebResource && bytes == other.bytes && mediaType == other.mediaType

    override fun hashCode(): Int = listOf(bytes, mediaType).hashCode()

    override fun toString(): String = "WebResource(size=${bytes.size}, mediaType=$mediaType)"

    /**
     * Makes resources.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * Makes a resource whose type follows from the ending of its name.
         *
         * @param path the name, such as `style.css`.
         * @param bytes the content.
         * @return the resource.
         * @since 1.0.0
         */
        public fun of(path: String, bytes: ByteString): WebResource =
            WebResource(bytes = bytes, mediaType = MediaTypes.of(path))
    }
}
