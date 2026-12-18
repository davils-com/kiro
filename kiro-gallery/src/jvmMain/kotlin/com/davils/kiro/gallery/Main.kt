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

import androidx.compose.ui.window.application
import com.davils.kiro.gallery.navigation.galleryApplication
import com.davils.kiro.gallery.navigation.startedRouter
import com.davils.kiro.ui.window.application.DesktopEnvironment
import kotlinx.coroutines.runBlocking

private const val NAME: String = "Kiro UI"

/**
 * Starts the gallery of Kiro as a desktop application.
 *
 * @since 1.0.0
 */
public fun main() {
    DesktopEnvironment.prepare(name = NAME)
    val gallery = galleryApplication()
    val router = checkNotNull(runBlocking { gallery.startedRouter() }) { "The navigation of the gallery did not start" }
    application(exitProcessOnExit = false) { GalleryApplication(router = router) }
    val _ = runBlocking { gallery.stop() }
}
