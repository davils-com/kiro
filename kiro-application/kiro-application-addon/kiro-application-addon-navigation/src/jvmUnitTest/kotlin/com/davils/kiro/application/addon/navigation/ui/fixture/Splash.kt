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

package com.davils.kiro.application.addon.navigation.ui.fixture

import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.window.ApplicationScope
import com.davils.kaddon.core.addon.AddonId
import com.davils.kiro.application.addon.navigation.ui.ApplicationStart
import com.davils.kiro.application.addon.navigation.ui.StartLook
import com.davils.kiro.application.addon.navigation.ui.StartScreen
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import java.util.concurrent.CopyOnWriteArrayList
import kotlin.time.Duration

internal class Splash(
    override val minimumDuration: Duration = Duration.ZERO,
    override val addons: Set<AddonId> = emptySet(),
    override val settleDuration: Duration = Duration.ZERO,
    override val look: StartLook = StartLook.Live,
) : StartScreen {
    @Volatile
    var start: ApplicationStart? = null
        private set

    @Volatile
    var isDark: Boolean? = null
        private set

    val shown: MutableList<Boolean> = CopyOnWriteArrayList()

    @Composable
    override fun ApplicationScope.Content(start: ApplicationStart) {
        val shown = Theme.current
        SideEffect {
            this@Splash.start = start
            isDark = shown.isDark
            this@Splash.shown += shown.isDark
        }
        val text = BROKEN.takeIf { start.failure != null } ?: SPLASH
        Text(text = text)
    }
}
