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

package com.davils.kiro.application.addon.navigation.shell

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * The shell that shows nothing but the outlet of the window, on the background of its style.
 *
 * Immutable.
 *
 * @property style the look of the shell, or `null` for the shell style of the theme.
 * @since 1.0.0
 */
public class PlainShell(public val style: ShellStyle? = null) : Shell {
    @Composable
    override fun ShellScope.Content() {
        val resolved = style ?: shellStyle()
        Outlet(modifier = Modifier.fillMaxSize().background(resolved.background))
    }

    override fun equals(other: Any?): Boolean = other is PlainShell && other.style == style

    override fun hashCode(): Int = style.hashCode()

    override fun toString(): String = "PlainShell(isStyled=${style != null})"
}
