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

import androidx.compose.ui.graphics.ImageBitmap
import com.davils.kore.core.annotation.DavilsDsl
import com.davils.kore.core.dsl.ValidatingBuilder

/**
 * Describes a [TransferContent]: one content in as many forms as possible. A form that is set again replaces the one
 * before; links, files and objects add up.
 *
 * Not thread-safe: a builder is used only while its block runs.
 *
 * @since 1.0.0
 */
@DavilsDsl
public class TransferContentBuilder internal constructor() : ValidatingBuilder<TransferContent>() {
    private val links: MutableList<String> = mutableListOf()
    private val files: MutableList<TransferFile> = mutableListOf()
    private val values: MutableMap<TransferKey<*>, Any> = mutableMapOf()
    private var text: String? = null
    private var html: String? = null
    private var image: ImageBitmap? = null

    override val subject: String get() = "content"

    /**
     * Sets the plain text, which nearly every program takes.
     *
     * @param text the text.
     * @since 1.0.0
     */
    public fun text(text: String) {
        checkOpen()
        this.text = text
    }

    /**
     * Sets the text with the markup of HTML. Set the plain [text] as well, for the programs that take no HTML.
     *
     * @param html the markup, whose foreign parts the caller has escaped.
     * @since 1.0.0
     */
    public fun html(html: String) {
        checkOpen()
        this.html = html
    }

    /**
     * Adds a link.
     *
     * @param uri the link, an absolute URI.
     * @since 1.0.0
     */
    public fun link(uri: String) {
        checkOpen()
        links += uri
    }

    /**
     * Sets the image.
     *
     * @param image the image.
     * @since 1.0.0
     */
    public fun image(image: ImageBitmap) {
        checkOpen()
        this.image = image
    }

    /**
     * Adds a file.
     *
     * @param file the file.
     * @since 1.0.0
     */
    public fun file(file: TransferFile) {
        checkOpen()
        files += file
    }

    /**
     * Adds an object of the application, which only this application can take, also in another of its windows.
     *
     * @param T the type of the object.
     * @param key the key under which it is taken.
     * @param value the object.
     * @since 1.0.0
     */
    public fun <T : Any> value(key: TransferKey<T>, value: T) {
        checkOpen()
        values[key] = value
    }

    override fun assemble(): TransferContent = TransferContent(
        text = text,
        html = html,
        image = image,
        links = links,
        files = files,
        values = values,
    )
}
