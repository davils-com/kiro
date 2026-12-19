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

package com.davils.kiro.ui.transfer.content

import androidx.compose.ui.graphics.ImageBitmap
import com.davils.kiro.ui.transfer.Limits
import com.davils.kiro.ui.transfer.ViolationCodes
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.collection.immutableList
import com.davils.kore.core.collection.immutableMap
import com.davils.kore.core.collection.immutableSet
import com.davils.kore.core.uri.UriReference
import com.davils.kore.core.validation.Validatable
import com.davils.kore.core.validation.ValidationScope
import kotlin.reflect.KProperty
import kotlin.reflect.cast

/**
 * One content in all the forms its source can offer, such as a cell of a table as text, as HTML and as the object
 * itself. Who takes it picks the form that fits best.
 *
 * What comes from outside is untrusted: [html] may hold scripts and is never to be shown as it is, and the scheme of a
 * link is to be checked before it is opened.
 *
 * Immutable. [transferContent] creates one.
 *
 * @property text the plain text, or `null` for none.
 * @property html the text with the markup of HTML, or `null` for none.
 * @property image the image, or `null` for none.
 * @param links the links.
 * @param files the files.
 * @param values the objects of the application.
 * @since 1.0.0
 */
public class TransferContent internal constructor(
    public val text: String?,
    public val html: String?,
    public val image: ImageBitmap?,
    links: List<String>,
    files: List<TransferFile>,
    values: Map<TransferKey<*>, Any>,
) : Validatable {
    private val objects: Map<TransferKey<*>, Any> = values.immutableMap()

    /**
     * The links, as absolute URIs.
     *
     * @since 1.0.0
     */
    public val links: List<String> = links.immutableList()

    /**
     * The files.
     *
     * @since 1.0.0
     */
    public val files: List<TransferFile> = files.immutableList()

    /**
     * The forms this content has.
     *
     * @since 1.0.0
     */
    public val kinds: Set<TransferKind>
        get() = buildSet {
            if (text != null) add(TransferKind.Text)
            if (html != null) add(TransferKind.Html)
            if (links.isNotEmpty()) add(TransferKind.Links)
            if (image != null) add(TransferKind.Image)
            if (files.isNotEmpty()) add(TransferKind.Files)
            if (objects.isNotEmpty()) add(TransferKind.Values)
        }

    /**
     * The keys of the objects of the application in this content.
     *
     * @since 1.0.0
     */
    public val keys: Set<TransferKey<*>> = values.keys.immutableSet()

    /**
     * Returns the object of the application under [key].
     *
     * @param T the type of the object.
     * @param key the key of the object.
     * @return the object, or `null` when this content has none under the key.
     * @since 1.0.0
     */
    public operator fun <T : Any> get(key: TransferKey<T>): T? {
        val found = objects[key] ?: return null
        return key.type.cast(found)
    }

    override fun ValidationScope.validate() {
        if (kinds.isEmpty()) fail("must have something to transfer", ViolationCodes.EMPTY)
        short(::text, text)
        short(::html, html)
        val pixels = image?.run { width.toLong() * height.toLong() } ?: 0L
        atMost(property = ::image, size = pixels, limit = Limits.MAX_IMAGE_PIXELS)
        atMost(property = ::files, size = files.size.toLong(), limit = Limits.MAX_FILES.toLong())
        atMost(property = ::keys, size = objects.size.toLong(), limit = Limits.MAX_VALUES.toLong())
        atMost(property = ::links, size = links.size.toLong(), limit = Limits.MAX_LINKS.toLong())
        if (links.size <= Limits.MAX_LINKS) each(::links, links) { link -> linked(link) }
    }

    /**
     * Shows which forms this content has, never what it holds.
     *
     * @return the content as text.
     * @since 1.0.0
     */
    override fun toString(): String = "TransferContent(kinds=$kinds, links=${links.size}, files=${files.size})"

    private fun ValidationScope.linked(link: String) {
        val isShort = link.length <= Limits.MAX_LINK_LENGTH
        if (!isShort) return fail("must have at most ${Limits.MAX_LINK_LENGTH} characters", ViolationCodes.TOO_LARGE)
        if (!isLink(link)) fail("must be an absolute URI", ViolationCodes.INVALID_LINK)
    }

    private fun ValidationScope.short(property: KProperty<*>, text: String?) {
        val length = text?.length ?: 0
        atMost(property = property, size = length.toLong(), limit = Limits.MAX_TEXT_LENGTH.toLong())
    }

    private fun ValidationScope.atMost(property: KProperty<*>, size: Long, limit: Long) {
        if (size > limit) fail(property, "must not be larger than $limit", ViolationCodes.TOO_LARGE)
    }
}

internal fun linksIn(lines: Sequence<String>): List<String> {
    val links = lines.map(String::trim).filter(::isLink)
    return links.take(Limits.MAX_LINKS + 1).toList()
}

internal fun isLink(text: String): Boolean {
    if (text.length > Limits.MAX_LINK_LENGTH) return false
    return UriReference.parseOrNull(text)?.isAbsolute == true
}
