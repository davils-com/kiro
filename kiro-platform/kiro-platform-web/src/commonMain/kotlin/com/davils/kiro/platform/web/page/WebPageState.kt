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
 * What can be seen of a page from outside.
 *
 * @property address where the page is, or `null` before the first one.
 * @property title the title the page gives itself, or an empty text. The page chooses it freely.
 * @property isLoading whether something is loading.
 * @property progress how much is loaded, from 0 to 1.
 * @property hasPrevious whether there is a page to go back to.
 * @property hasNext whether there is a page to go forward to.
 * @property zoom how large the page is shown, where 1 is its own size.
 * @property dialog what the page asks the person, or `null`. The page waits until it is answered.
 * @property failure why the last page did not load, or `null`.
 * @since 1.0.0
 */
public class WebPageState(
    public val address: WebAddress? = null,
    public val title: String = "",
    public val isLoading: Boolean = false,
    public val progress: Float = 0f,
    public val hasPrevious: Boolean = false,
    public val hasNext: Boolean = false,
    public val zoom: Float = 1f,
    public val dialog: WebDialog? = null,
    public val failure: WebFailure? = null,
) {
    /**
     * Returns a copy of this [WebPageState] with the given values replaced and every other value kept.
     *
     * @param address where the page is.
     * @param title the title of the page.
     * @param isLoading whether something is loading.
     * @param progress how much is loaded.
     * @param hasPrevious whether there is a page to go back to.
     * @param hasNext whether there is a page to go forward to.
     * @param zoom how large the page is shown.
     * @param failure why the last page did not load.
     * @return the changed copy.
     * @since 1.0.0
     */
    public fun copy(
        address: WebAddress? = this.address,
        title: String = this.title,
        isLoading: Boolean = this.isLoading,
        progress: Float = this.progress,
        hasPrevious: Boolean = this.hasPrevious,
        hasNext: Boolean = this.hasNext,
        zoom: Float = this.zoom,
        failure: WebFailure? = this.failure,
    ): WebPageState = WebPageState(
        address = address,
        title = title,
        isLoading = isLoading,
        progress = progress,
        hasPrevious = hasPrevious,
        hasNext = hasNext,
        zoom = zoom,
        dialog = dialog,
        failure = failure,
    )

    internal fun asking(dialog: WebDialog?): WebPageState = WebPageState(
        address = address,
        title = title,
        isLoading = isLoading,
        progress = progress,
        hasPrevious = hasPrevious,
        hasNext = hasNext,
        zoom = zoom,
        dialog = dialog,
        failure = failure,
    )

    override fun equals(other: Any?): Boolean = other is WebPageState && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "WebPageState(${values().joinToString()})"

    private fun values(): List<Any?> =
        listOf(address, title, isLoading, progress, hasPrevious, hasNext, zoom, dialog, failure)
}
