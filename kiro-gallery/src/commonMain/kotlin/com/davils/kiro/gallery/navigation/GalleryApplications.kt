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

import com.davils.kheck.core.sink.console.console
import com.davils.kheck.core.terminal.ConsoleTarget
import com.davils.kiro.application.addon.logging.Logging
import com.davils.kiro.application.addon.navigation.Navigation
import com.davils.kiro.application.addon.navigation.Router
import com.davils.kiro.application.addon.navigation.window.WindowPlatform
import com.davils.kiro.application.addon.process.Process
import com.davils.kiro.application.core.Application
import com.davils.kiro.application.core.kiro

internal fun galleryApplication(platform: WindowPlatform = WindowPlatform.MULTIPLE): Application = kiro {
    identity {
        name = GALLERY_NAME
        version = GALLERY_VERSION
    }
    kaddon {
        install(Logging) { kheck { console { target = ConsoleTarget.StandardError } } }
        install(Process)
        install(Navigation) {
            this.platform = platform
            gallery()
        }
    }
}

internal suspend fun Application.startedRouter(): Router? = host.startedRouter()
