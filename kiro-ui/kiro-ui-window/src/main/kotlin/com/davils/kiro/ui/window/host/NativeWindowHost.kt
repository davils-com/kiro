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

@file:OptIn(DavilsInternal::class)

package com.davils.kiro.ui.window.host

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.awt.ComposeWindow
import androidx.compose.ui.awt.SwingWindow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.FrameWindowScope
import androidx.compose.ui.window.WindowDecoration
import com.davils.kiro.ui.window.frame.JdkWindowFrameApi
import com.davils.kiro.ui.window.frame.WindowFrameApi
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.annotation.DavilsPlatformBinding
import com.davils.kore.core.failure.isolated
import com.jetbrains.JBR
import java.awt.EventQueue
import java.awt.GraphicsDevice.WindowTranslucency.PERPIXEL_TRANSLUCENT
import java.awt.GraphicsEnvironment
import java.util.concurrent.atomic.AtomicBoolean

@OptIn(ExperimentalComposeUiApi::class)
@DavilsPlatformBinding
internal object NativeWindowHost : WindowHost {
    override val isDecorationSupported: Boolean by lazy { JBR.isWindowDecorationsSupported() }

    override val isTransparencySupported: Boolean by lazy {
        val screen = isolated { GraphicsEnvironment.getLocalGraphicsEnvironment().defaultScreenDevice }
        screen.getOrNull()?.isWindowTranslucencySupported(PERPIXEL_TRANSLUCENT) == true
    }

    @Composable
    override fun Open(spec: WindowSpec, content: @Composable FrameWindowScope.(WindowFrameApi) -> Unit) {
        val options = spec.options
        val isNeeded = remember { AtomicBoolean(true) }
        DisposableEffect(isNeeded) { onDispose { isNeeded.set(false) } }
        SwingWindow(
            onCloseRequest = spec.onCloseRequest,
            state = spec.state,
            visible = options.isVisible,
            title = spec.title,
            icon = options.icon,
            decoration = decorationOf(spec),
            transparent = spec.isTransparent,
            resizable = spec.isResizable,
            alwaysOnTop = options.isAlwaysOnTop,
            onPreviewKeyEvent = options.onPreviewKeyEvent,
            onKeyEvent = options.onKeyEvent,
            init = { window ->
                window.isAutoRequestFocus = options.isFocusedOnOpen
                EventQueue.invokeLater { if (isNeeded.get()) realize(window) }
            },
        ) {
            val api = remember(window) { JdkWindowFrameApi(window) }
            content(api)
        }
    }

    private fun decorationOf(spec: WindowSpec): WindowDecoration {
        val undecorated = WindowDecoration.Undecorated(resizerThickness = 0.dp).takeIf { spec.isUndecorated }
        return undecorated ?: WindowDecoration.SystemDefault
    }

    private fun realize(window: ComposeWindow) {
        if (!window.isDisplayable) window.addNotify()
    }
}
