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
import androidx.compose.ui.Modifier
import com.davils.kiro.ui.components.menubar.DesktopPlatform
import com.davils.kiro.ui.components.menubar.Menubar
import com.davils.kiro.ui.components.menubar.MenubarOptions
import com.davils.kiro.ui.components.menubar.MenubarScope
import com.davils.kiro.ui.components.menubar.MenubarState
import com.davils.kiro.ui.components.menubar.MenubarStyle
import com.davils.kiro.ui.components.menubar.WindowMenubar

@Composable
internal actual fun PlatformMenubar(
    modifier: Modifier,
    state: MenubarState,
    options: MenubarOptions,
    style: MenubarStyle,
    onLeave: () -> Unit,
    content: MenubarScope.() -> Unit,
) {
    val frame = LocalFrameWindow.current
    if (frame == null) {
        Menubar(
            modifier = modifier,
            state = state,
            options = options,
            style = style,
            onLeave = onLeave,
            content = content,
        )
        return
    }
    with(frame.scope) {
        WindowMenubar(
            modifier = modifier,
            platform = frame.platform,
            state = state,
            options = options,
            style = style,
            onLeave = onLeave,
            content = content,
        )
    }
}

@Composable
internal actual fun isMenubarNative(): Boolean = LocalFrameWindow.current?.platform == DesktopPlatform.MacOs
