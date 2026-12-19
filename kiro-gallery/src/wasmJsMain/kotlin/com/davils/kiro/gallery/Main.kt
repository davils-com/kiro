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

import com.davils.kiro.application.addon.navigation.ui.browser
import com.davils.kiro.gallery.navigation.galleryApplication

private const val GOOGLE_FONTS: String = "https://fonts.gstatic.com/s/"

/**
 * Starts the gallery of Kiro in the browser, filling the page it is loaded into, with an address for every demo.
 *
 * @since 1.0.0
 */
public suspend fun main() {
    val gallery = galleryApplication(platform = { browser { fallbackFonts = GOOGLE_FONTS } })
    val _ = gallery.run()
}
