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

package com.davils.kiro.gallery.fixture

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import com.davils.kiro.application.addon.navigation.Router
import com.davils.kiro.application.addon.navigation.shell.WindowContent
import com.davils.kiro.application.addon.navigation.window.WindowHandle
import com.davils.kiro.gallery.shell.GalleryShell
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.ThemeProvider

@Composable
internal fun ControlledGallery(router: Router, window: WindowHandle) {
    val appearance by router.appearance.value.collectAsState()
    val shell = remember(router) { GalleryShell(router) }
    val theme = Theme.dark().takeIf { appearance.isDark(isSystemDark = false) } ?: Theme.light()
    ThemeProvider(theme = theme) { WindowContent(router = router, window = window, shell = shell) }
}

@OptIn(ExperimentalTestApi::class)
internal fun galleryShown(steps: suspend ComposeUiTest.(router: Router, window: WindowHandle) -> Unit) {
    runComposeUiTest {
        withGallery { router, window ->
            setContent { ControlledGallery(router = router, window = window) }
            steps(router, window)
        }
    }
}
