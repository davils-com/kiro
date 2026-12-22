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

package com.davils.kiro.application.addon.navigation.outlet

import androidx.compose.runtime.Immutable
import com.davils.kiro.ui.components.alertdialog.AlertDialogSize
import com.davils.kiro.ui.components.alertdialog.AlertDialogStyle
import com.davils.kiro.ui.components.button.ButtonVariant

/**
 * The look of a [LeaveDialog].
 *
 * @property dialog the style of the alert dialog.
 * @property size the size of the alert dialog.
 * @property leaveVariant the variant of the button that leaves the entry.
 * @property stayVariant the variant of the button that stays on the entry.
 * @property leaveLabel the text of the button that leaves the entry.
 * @property stayLabel the text of the button that stays on the entry.
 * @since 1.0.0
 */
@Immutable
public class LeaveDialogStyle(
    public val dialog: AlertDialogStyle,
    public val size: AlertDialogSize,
    public val leaveVariant: ButtonVariant,
    public val stayVariant: ButtonVariant,
    public val leaveLabel: String,
    public val stayLabel: String,
) {
    /**
     * Returns a copy of this [LeaveDialogStyle] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        dialog: AlertDialogStyle = this.dialog,
        size: AlertDialogSize = this.size,
        leaveVariant: ButtonVariant = this.leaveVariant,
        stayVariant: ButtonVariant = this.stayVariant,
        leaveLabel: String = this.leaveLabel,
        stayLabel: String = this.stayLabel,
    ): LeaveDialogStyle = LeaveDialogStyle(
        dialog = dialog,
        size = size,
        leaveVariant = leaveVariant,
        stayVariant = stayVariant,
        leaveLabel = leaveLabel,
        stayLabel = stayLabel,
    )

    override fun equals(other: Any?): Boolean = other is LeaveDialogStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "LeaveDialogStyle(" +
        "dialog=$dialog, " +
        "size=$size, " +
        "leaveVariant=$leaveVariant, " +
        "stayVariant=$stayVariant, " +
        "leaveLabel=$leaveLabel, " +
        "stayLabel=$stayLabel)"

    private fun values(): List<Any?> = listOf(dialog, size, leaveVariant, stayVariant, leaveLabel, stayLabel)
}
