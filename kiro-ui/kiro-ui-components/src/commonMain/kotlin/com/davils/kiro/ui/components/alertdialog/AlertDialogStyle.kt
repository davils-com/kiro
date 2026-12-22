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

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.components.dialog.DialogStyle

/**
 * The look of an [AlertDialog] and its parts.
 *
 * @property dialog the look of the panel, its texts, its footer and the scrim, with the width of the size.
 * @property textGap the space between the title and the description, and below the media of a small dialog.
 * @property mediaGap the space between the media and the texts next to it.
 * @property mediaSize the width and height of an [AlertDialogMedia].
 * @property mediaShape the shape of an [AlertDialogMedia].
 * @property mediaContainer the background color of an [AlertDialogMedia].
 * @property mediaIconSize the size of the icon in an [AlertDialogMedia].
 * @since 1.0.0
 */
@Immutable
public class AlertDialogStyle(
    public val dialog: DialogStyle,
    public val textGap: Dp,
    public val mediaGap: Dp,
    public val mediaSize: Dp,
    public val mediaShape: Shape,
    public val mediaContainer: Color,
    public val mediaIconSize: Dp,
) {
    /**
     * Returns a copy of this [AlertDialogStyle] with the given values replaced and every other value kept.
     *
     * @param dialog the new value of [dialog].
     * @param textGap the new value of [textGap].
     * @param mediaGap the new value of [mediaGap].
     * @param mediaSize the new value of [mediaSize].
     * @param mediaShape the new value of [mediaShape].
     * @param mediaContainer the new value of [mediaContainer].
     * @param mediaIconSize the new value of [mediaIconSize].
     * @return the copy.
     * @since 1.0.0
     */
    public fun copy(
        dialog: DialogStyle = this.dialog,
        textGap: Dp = this.textGap,
        mediaGap: Dp = this.mediaGap,
        mediaSize: Dp = this.mediaSize,
        mediaShape: Shape = this.mediaShape,
        mediaContainer: Color = this.mediaContainer,
        mediaIconSize: Dp = this.mediaIconSize,
    ): AlertDialogStyle = AlertDialogStyle(
        dialog = dialog,
        textGap = textGap,
        mediaGap = mediaGap,
        mediaSize = mediaSize,
        mediaShape = mediaShape,
        mediaContainer = mediaContainer,
        mediaIconSize = mediaIconSize,
    )

    override fun equals(other: Any?): Boolean = other is AlertDialogStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "AlertDialogStyle(" +
        "dialog=$dialog, " +
        "textGap=$textGap, " +
        "mediaGap=$mediaGap, " +
        "mediaSize=$mediaSize, " +
        "mediaShape=$mediaShape, " +
        "mediaContainer=$mediaContainer, " +
        "mediaIconSize=$mediaIconSize)"

    private fun values(): List<Any?> = listOf(
        dialog,
        textGap,
        mediaGap,
        mediaSize,
        mediaShape,
        mediaContainer,
        mediaIconSize,
    )
}
