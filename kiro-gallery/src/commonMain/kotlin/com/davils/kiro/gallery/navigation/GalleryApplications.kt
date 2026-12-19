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

package com.davils.kiro.gallery.navigation

import com.davils.kaddon.core.HostBuilder
import com.davils.kheck.core.sink.console.console
import com.davils.kheck.core.terminal.ConsoleTarget
import com.davils.kiro.application.addon.config.Config
import com.davils.kiro.application.addon.config.crash.crashReports
import com.davils.kiro.application.addon.filesystem.FileSystem
import com.davils.kiro.application.addon.logging.Logging
import com.davils.kiro.application.addon.logging.config.logging
import com.davils.kiro.application.addon.navigation.Navigation
import com.davils.kiro.application.addon.navigation.config.appearance
import com.davils.kiro.application.addon.navigation.config.windows
import com.davils.kiro.application.addon.navigation.ui.InterfaceBuilder
import com.davils.kiro.application.addon.process.Process
import com.davils.kiro.application.addon.shortcut.Shortcuts
import com.davils.kiro.application.addon.shortcut.config.shortcuts
import com.davils.kiro.application.addon.translation.Translation
import com.davils.kiro.application.addon.translation.config.language
import com.davils.kiro.application.core.Application
import com.davils.kiro.application.core.kiro
import com.davils.kiro.gallery.shell.GalleryShell
import com.davils.kiro.gallery.shell.NewWindow
import com.davils.kiro.gallery.shell.ShowShortcuts
import com.davils.kiro.gallery.shell.SwitchTheme
import com.davils.kiro.gallery.texts.GalleryLanguages

internal const val GALLERY_TITLE: String = "Kiro UI"

internal fun galleryApplication(
    platform: InterfaceBuilder.() -> Unit = {},
    addons: HostBuilder.() -> Unit = {},
): Application = kiro {
    identity {
        name = GALLERY_NAME
        version = GALLERY_VERSION
    }
    kaddon {
        install(Logging) { kheck { console { target = ConsoleTarget.StandardError } } }
        install(Process)
        install(FileSystem) { isVolatileAllowed = true }
        install(Config) {
            logging()
            appearance()
            windows()
            shortcuts()
            crashReports()
            language()
        }
        install(Translation) {
            languages(GalleryLanguages)
            isDraftAllowed = true
        }
        install(Shortcuts) { actions(NewWindow, SwitchTheme, ShowShortcuts) }
        install(Navigation) {
            gallery()
            ui {
                title { _, text -> "$text · $GALLERY_TITLE" }
                shell { router -> GalleryShell(router) }
                platform()
            }
        }
        addons()
    }
}
