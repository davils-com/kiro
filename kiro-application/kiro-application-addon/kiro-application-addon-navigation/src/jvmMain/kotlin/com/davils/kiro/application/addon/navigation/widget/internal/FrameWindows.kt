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

package com.davils.kiro.application.addon.navigation.widget.internal

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.window.FrameWindowScope
import com.davils.kiro.ui.components.menubar.DesktopPlatform

internal val LocalFrameWindow: ProvidableCompositionLocal<MenubarFrame?> = staticCompositionLocalOf { null }

@Composable
internal fun FrameWindowScope.FrameWindow(platform: DesktopPlatform, content: @Composable () -> Unit) {
    val frame = remember(this, platform) { MenubarFrame(scope = this, platform = platform) }
    CompositionLocalProvider(LocalFrameWindow provides frame, content = content)
}
