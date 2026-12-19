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

@file:OptIn(ExperimentalWasmJsInterop::class)

package com.davils.kiro.application.addon.navigation.host.internal

import com.davils.kiro.translation.core.locale.Language
import com.davils.kiro.translation.core.locale.TextDirection

internal object WindowBrowser : BrowserApi {
    override val location: String get() = locationOf()

    override val marker: Int? get() = markerOf().takeIf { found -> found >= 0 }

    override fun push(marker: Int, url: String) {
        pushState(marker = marker, url = url)
    }

    override fun replace(marker: Int, url: String) {
        replaceState(marker = marker, url = url)
    }

    override fun go(delta: Int) {
        goBy(delta)
    }

    override fun retitle(text: String) {
        setTitle(text)
    }

    fun speak(language: Language) {
        val direction = "rtl".takeIf { language.direction == TextDirection.RightToLeft } ?: "ltr"
        setLanguage(tag = "$language".takeUnless { language == Language.Root }.orEmpty(), direction = direction)
    }

    override fun takeFocus() {
        focusCanvas()
    }

    override fun listen(onPop: (marker: Int?) -> Unit): () -> Unit {
        val listener = addPopListener { marker -> onPop(marker.takeIf { found -> found >= 0 }) }
        return { removePopListener(listener) }
    }

    override fun toString(): String = "WindowBrowser"
}
