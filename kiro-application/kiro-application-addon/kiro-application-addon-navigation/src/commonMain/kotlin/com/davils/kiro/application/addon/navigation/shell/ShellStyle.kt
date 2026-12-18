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

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.core.style.Border

/**
 * The look of the ready shells [SidebarShell], [TabbedShell] and [PlainShell].
 *
 * @property background the color behind the shell.
 * @property toolbarPadding the padding around the toolbar of a shell.
 * @property toolbarGap the space between the parts of the toolbar.
 * @property divider the line between the toolbar and the outlet.
 * @since 1.0.0
 */
@Immutable
public class ShellStyle(
    public val background: Color,
    public val toolbarPadding: Dp,
    public val toolbarGap: Dp,
    public val divider: Border,
) {
    /**
     * Returns a copy of this [ShellStyle] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        background: Color = this.background,
        toolbarPadding: Dp = this.toolbarPadding,
        toolbarGap: Dp = this.toolbarGap,
        divider: Border = this.divider,
    ): ShellStyle = ShellStyle(
        background = background,
        toolbarPadding = toolbarPadding,
        toolbarGap = toolbarGap,
        divider = divider,
    )

    override fun equals(other: Any?): Boolean = other is ShellStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "ShellStyle(" +
        "background=$background, " +
        "toolbarPadding=$toolbarPadding, " +
        "toolbarGap=$toolbarGap, " +
        "divider=$divider)"

    private fun values(): List<Any?> = listOf(
        background,
        toolbarPadding,
        toolbarGap,
        divider,
    )
}
