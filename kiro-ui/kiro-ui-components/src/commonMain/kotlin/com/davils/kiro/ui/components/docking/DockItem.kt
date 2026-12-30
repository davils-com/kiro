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
package com.davils.kiro.ui.components.docking

import androidx.compose.foundation.layout.RowScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import com.davils.kiro.ui.icons.IconGraphic

/**
 * What a [DockArea] shows for a view of its layout.
 *
 * The [content] moves with the view: between the groups of a window it keeps everything it remembers, and into another
 * window or behind another tab everything it remembers with `rememberSaveable`.
 *
 * @property title the name of the view, on its tab, beside its icon and to a screen reader.
 * @property icon the icon of the view; without one, a stripe shows the first letter of the [title].
 * @property badge a short text such as a number on the tab and on the icon, or `null` for none.
 * @property isClosable whether the user can close the view.
 * @property actions the buttons beside the title while the view is an open tool window, or `null` for none.
 * @property content what the view shows.
 * @since 1.0.0
 */
@Immutable
public class DockItem(
    public val title: String,
    public val icon: IconGraphic? = null,
    public val badge: String? = null,
    public val isClosable: Boolean = true,
    public val actions: (@Composable RowScope.() -> Unit)? = null,
    public val content: @Composable () -> Unit,
) {
    override fun toString(): String = "DockItem(isClosable=$isClosable)"
}
