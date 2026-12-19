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

import com.davils.kiro.application.addon.config.Config
import com.davils.kiro.application.addon.desktop.DesktopBuilder
import com.davils.kiro.application.addon.filesystem.FileSystem
import com.davils.kiro.application.addon.logging.Logging
import com.davils.kiro.application.addon.navigation.Navigation
import com.davils.kiro.application.addon.process.Process
import com.davils.kiro.application.addon.translation.Translation
import com.davils.kiro.gallery.navigation.GALLERY_TITLE
import com.davils.kiro.gallery.shell.showDark
import com.davils.kiro.gallery.texts.GalleryTexts
import com.davils.kiro.ui.window.tray.TrayIcon

private val icon: TrayIcon = TrayIcon(light = GalleryMark(isDark = false), dark = GalleryMark(isDark = true))

internal fun DesktopBuilder.galleryDesktop() {
    splash {
        name = GALLERY_TITLE
        subtitle(GalleryTexts.splash.subtitle)
        vendor = "Davils"
        step(Logging, GalleryTexts.splash.log)
        step(Process, GalleryTexts.splash.process)
        step(FileSystem, GalleryTexts.splash.files)
        step(Config, GalleryTexts.splash.configuration)
        step(Translation, GalleryTexts.splash.languages)
        step(Navigation, GalleryTexts.splash.demos)
        style { gallerySplashWindowStyle() }
        content { start -> GallerySplash(start) }
    }
    tray {
        icon { icon }
        tooltip = GALLERY_TITLE
        menu {
            show(GalleryTexts.tray.show(GALLERY_TITLE))
            checkbox(
                label = GalleryTexts.tray.dark.text(),
                checked = isDark,
                onCheckedChange = { dark -> session.launch { val _ = router.appearance.showDark(dark) } },
            )
            separator()
            quit(GalleryTexts.tray.quit)
        }
    }
    notifications {
        applicationId = "com.davils.kiro.gallery"
        name = GALLERY_TITLE
    }
}
