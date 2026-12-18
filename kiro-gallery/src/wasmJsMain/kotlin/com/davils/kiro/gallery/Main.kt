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

package com.davils.kiro.gallery

import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.window.ComposeViewport
import com.davils.kiro.application.addon.navigation.Router
import com.davils.kiro.application.addon.navigation.host.WebWindow
import com.davils.kiro.application.addon.navigation.host.WebWindowPlatform
import com.davils.kiro.gallery.navigation.galleryApplication
import com.davils.kiro.gallery.navigation.startedRouter
import com.davils.kiro.gallery.shell.Appearance
import com.davils.kiro.gallery.shell.GalleryShell
import com.davils.kiro.ui.core.ThemeProvider

private const val TITLE: String = "Kiro UI"

/**
 * Starts the gallery of Kiro in the browser, filling the page it is loaded into, with an address for every demo.
 *
 * @since 1.0.0
 */
@OptIn(ExperimentalComposeUiApi::class)
public fun main() {
    val gallery = galleryApplication(platform = WebWindowPlatform())
    ComposeViewport {
        val appearance = remember { Appearance() }
        val router by produceState<Router?>(initialValue = null) { value = gallery.startedRouter() }
        ThemeProvider(theme = appearance.theme) {
            router?.let { found ->
                val shell = remember(found) { GalleryShell(appearance = appearance, windows = found.windows) }
                WebWindow(router = found, shell = shell, title = { _, text -> "$text · $TITLE" })
            }
        }
    }
}
