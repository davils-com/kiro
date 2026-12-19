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

package com.davils.kiro.application.addon.desktop.internal

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.window.ApplicationScope
import com.davils.kiro.application.addon.navigation.ui.ApplicationPart
import com.davils.kiro.application.addon.navigation.ui.DesktopSession

internal class NotificationPart(private val center: () -> NotificationCenter?) : ApplicationPart {
    @Composable
    override fun ApplicationScope.Content(session: DesktopSession) {
        DisposableEffect(session) {
            val attached = center()
            attached?.attach(session)
            onDispose { attached?.detach(session) }
        }
    }
}
