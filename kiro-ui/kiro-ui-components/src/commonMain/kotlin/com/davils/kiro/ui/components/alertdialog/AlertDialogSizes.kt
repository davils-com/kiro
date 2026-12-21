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

package com.davils.kiro.ui.components.alertdialog

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.invoke

internal val LocalAlertDialogSize = staticCompositionLocalOf<AlertDialogSize> { AlertDialogSize.Default }

private val widths: Map<AlertDialogSize, (Theme) -> Dp> = mapOf(
    AlertDialogSize.Default to { theme -> theme.spacing(steps = 96f) },
    AlertDialogSize.Sm to { theme -> theme.spacing(steps = 80f) },
)

internal fun maxWidthOf(theme: Theme, size: AlertDialogSize): Dp {
    val width = requireNotNull(widths[size]) { "No default width for the alert dialog size $size." }
    return width(theme)
}

internal fun mediaSizeOf(theme: Theme): Dp = theme.spacing(steps = 10f)

internal fun mediaIconSizeOf(theme: Theme): Dp = theme.spacing(steps = 6f)

internal fun mediaGapOf(theme: Theme): Dp = theme.spacing(steps = 4f)

internal fun textGapOf(theme: Theme): Dp = theme.spacing(steps = 1.5f)
