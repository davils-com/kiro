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

package com.davils.kiro.ui.window.application

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.davils.kiro.ui.core.translation.LocalFormats
import com.davils.kiro.ui.window.texts.WindowTexts

/**
 * Returns the texts of the application menu in the language of the composition, to pass them to [applicationMenu].
 *
 * @return the texts.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun applicationMenuLabels(): ApplicationMenuLabels {
    val formats = LocalFormats.current
    return ApplicationMenuLabels(
        about = WindowTexts.menu.about.text(formats),
        settings = WindowTexts.menu.settings.text(formats),
        quit = WindowTexts.menu.quit.text(formats),
    )
}
