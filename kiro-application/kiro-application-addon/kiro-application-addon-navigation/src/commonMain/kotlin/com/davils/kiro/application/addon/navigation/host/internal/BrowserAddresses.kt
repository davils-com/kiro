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

package com.davils.kiro.application.addon.navigation.host.internal

import com.davils.kiro.application.addon.navigation.link.Links
import com.davils.kiro.application.addon.navigation.route.Presentation
import com.davils.kiro.application.addon.navigation.stack.Entry
import com.davils.kiro.application.addon.navigation.window.WindowHandle

internal class BrowserAddresses(
    private val links: Links,
    private val window: WindowHandle,
    private val browser: BrowserApi,
    private val basePath: String,
) {
    val current: String get() = links.linkOf(window)?.let { link -> basePath + link.text } ?: browser.location

    val local: String get() {
        val location = browser.location
        val isBased = basePath.isNotEmpty() && location.startsWith(basePath)
        if (!isBased) return location
        return location.removePrefix(basePath).ifEmpty { "/" }
    }

    val isShown: Boolean get() = local == links.linkOf(window)?.text

    fun of(entry: Entry): String {
        val entries = window.pages.stack.value.entries
        if (entry == entries.last()) return current
        val below = entries.subList(fromIndex = 0, toIndex = entries.indexOf(entry) + 1)
        val page = below.lastOrNull { found -> found.destination.presentation == Presentation.Page }
        val link = page?.run { target.linkOf() }
        return link?.let { found -> basePath + found.text } ?: browser.location
    }

    override fun toString(): String = "BrowserAddresses(${window.id})"
}
