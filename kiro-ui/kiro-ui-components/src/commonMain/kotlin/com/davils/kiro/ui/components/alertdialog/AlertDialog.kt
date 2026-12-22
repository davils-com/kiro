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

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import com.davils.kiro.ui.components.InlineScope
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.dialog.BleedingFooter
import com.davils.kiro.ui.components.dialog.DialogPanel
import com.davils.kiro.ui.components.primitive.overlay.ModalLayer
import com.davils.kiro.ui.components.primitive.overlay.PaneDescription
import com.davils.kiro.ui.components.primitive.overlay.PaneTitle
import com.davils.kiro.ui.components.primitive.overlay.dialogTransitions
import com.davils.kiro.ui.components.primitive.surface.surface
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.components.theme
import com.davils.kiro.ui.core.accessibility.scaledWithText
import com.davils.kiro.ui.icons.IconStyle
import com.davils.kiro.ui.icons.LocalIconStyle

/**
 * A modal dialog that asks the user to confirm or cancel an action and, unlike a dialog, is not dismissed by a click on
 * its scrim.
 *
 * The dialog shows over a scrim in the middle of the window while [open] is true and asks to be closed when Escape is
 * pressed. Its width is limited by [size], which also decides how [AlertDialogHeader], [AlertDialogTitle],
 * [AlertDialogDescription], [AlertDialogAction] and [AlertDialogCancel] lay out their content.
 *
 * @param open whether the dialog is shown.
 * @param onOpenChange called with `false` when the dialog asks to be closed.
 * @param modifier the modifier of the panel of the dialog.
 * @param size the size of the dialog.
 * @param style the style of the dialog.
 * @param content the content of the dialog, laid out in a column.
 * @throws IllegalArgumentException if [size] is one the styles of the theme do not know.
 * @since 1.0.0
 */
@Composable
public fun AlertDialog(
    open: Boolean,
    onOpenChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    size: AlertDialogSize = AlertDialogSize.Default,
    style: AlertDialogStyle = alertDialogStyle(size),
    content: @Composable ColumnScope.() -> Unit,
) {
    val dialog = style.dialog
    val context = remember(key1 = size, key2 = style) { AlertDialogContext(size = size, style = style) }
    ModalLayer(
        isOpen = open,
        onDismiss = { onOpenChange(false) },
        isScrimDismissing = false,
        scrim = dialog.scrim,
        transitions = dialogTransitions(theme.motion),
        alignment = Alignment.Center,
    ) {
        CompositionLocalProvider(LocalAlertDialog provides context) {
            DialogPanel(modifier = modifier, style = dialog) {
                Column(
                    modifier = Modifier.padding(dialog.panel.padding),
                    verticalArrangement = Arrangement.spacedBy(dialog.gap),
                    content = content,
                )
            }
        }
    }
}

/**
 * The header of an [AlertDialog]: an optional media next to its title and description, or centered above them in a
 * dialog of size [AlertDialogSize.Sm].
 *
 * @param modifier the modifier of the header.
 * @param media the media of the header, such as an [AlertDialogMedia], or `null` for none.
 * @param style the style whose gaps separate the media and the texts, by default the one of the dialog.
 * @param content the title and description of the header, laid out in a column.
 * @since 1.0.0
 */
@Composable
public fun AlertDialogHeader(
    modifier: Modifier = Modifier,
    media: (@Composable () -> Unit)? = null,
    style: AlertDialogStyle = partStyle(),
    content: @Composable ColumnScope.() -> Unit,
) {
    val isCompact = LocalAlertDialog.current?.size == AlertDialogSize.Sm
    if (isCompact) {
        Column(
            modifier = modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(style.textGap),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            media?.invoke()
            content()
        }
        return
    }
    Row(modifier = modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(style.mediaGap)) {
        media?.invoke()
        Column(verticalArrangement = Arrangement.spacedBy(style.textGap), content = content)
    }
}

/**
 * A square box in the media color of the style that holds an icon in the header of an [AlertDialog].
 *
 * @param modifier the modifier of the box.
 * @param style the look of the box, by default the one of the dialog.
 * @param content the content of the box, usually an icon, centered in it.
 * @since 1.0.0
 */
@Composable
public fun AlertDialogMedia(
    modifier: Modifier = Modifier,
    style: AlertDialogStyle = partStyle(),
    content: @Composable () -> Unit,
) {
    Box(
        modifier = modifier
            .size(style.mediaSize.scaledWithText())
            .surface(shape = style.mediaShape, color = style.mediaContainer),
        contentAlignment = Alignment.Center,
    ) {
        CompositionLocalProvider(LocalIconStyle provides IconStyle(size = style.mediaIconSize), content = content)
    }
}

/**
 * The title of an [AlertDialog], centered in a dialog of size [AlertDialogSize.Sm] and aligned to the start otherwise.
 *
 * @param text the title.
 * @param modifier the modifier of the title.
 * @param style the style of the dialog whose title style is used, by default the enclosing one.
 * @since 1.0.0
 */
@Composable
public fun AlertDialogTitle(text: String, modifier: Modifier = Modifier, style: AlertDialogStyle = partStyle()) {
    PaneTitle(text)
    Text(
        text = text,
        modifier = modifier.semantics { heading() },
        style = style.dialog.titleStyle.copy(textAlign = alignOf(LocalAlertDialog.current?.size)),
    )
}

/**
 * The description of an [AlertDialog], centered in a dialog of size [AlertDialogSize.Sm] and aligned to the start
 * otherwise.
 *
 * @param text the description.
 * @param modifier the modifier of the description.
 * @param style the style of the dialog whose description style and color are used, by default the
 * enclosing one.
 * @since 1.0.0
 */
@Composable
public fun AlertDialogDescription(text: String, modifier: Modifier = Modifier, style: AlertDialogStyle = partStyle()) {
    PaneDescription(text)
    Text(
        text = text,
        modifier = modifier,
        style = style.dialog.descriptionStyle.copy(textAlign = alignOf(LocalAlertDialog.current?.size)),
        color = style.dialog.descriptionColor,
    )
}

/**
 * The footer of an [AlertDialog]: a row at the bottom edge of the dialog, with the footer container and border of the
 * style, that aligns its actions to the end.
 *
 * @param modifier the modifier of the footer.
 * @param style the style of the dialog, by default the one the footer is placed in.
 * @param content the actions of the footer, such as [AlertDialogAction] and [AlertDialogCancel].
 * @since 1.0.0
 */
@Composable
public fun AlertDialogFooter(
    modifier: Modifier = Modifier,
    style: AlertDialogStyle = partStyle(),
    content: @Composable RowScope.() -> Unit,
) {
    BleedingFooter(style = style.dialog, modifier = modifier, content = content)
}

/**
 * The button of an [AlertDialog] that performs the action; in a dialog of size [AlertDialogSize.Sm] it shares the width
 * of the footer with the other buttons.
 *
 * @param onClick called when the button is clicked.
 * @param modifier the modifier of the button.
 * @param variant the variant of the button.
 * @param content the content of the button.
 * @since 1.0.0
 */
@Composable
public fun RowScope.AlertDialogAction(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: ButtonVariant = ButtonVariant.Default,
    content: @Composable InlineScope.() -> Unit,
) {
    Button(onClick = onClick, modifier = modifier.then(stretchOf(this)), variant = variant, content = content)
}

/**
 * The button of an [AlertDialog] that cancels the action, drawn as an outline button by default; in a dialog of size
 * [AlertDialogSize.Sm] it shares the width of the footer with the other buttons.
 *
 * @param onClick called when the button is clicked.
 * @param modifier the modifier of the button.
 * @param variant the variant of the button.
 * @param content the content of the button.
 * @since 1.0.0
 */
@Composable
public fun RowScope.AlertDialogCancel(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: ButtonVariant = ButtonVariant.Outline,
    content: @Composable InlineScope.() -> Unit,
) {
    Button(onClick = onClick, modifier = modifier.then(stretchOf(this)), variant = variant, content = content)
}

@Composable
private fun stretchOf(scope: RowScope): Modifier {
    if (LocalAlertDialog.current?.size != AlertDialogSize.Sm) return Modifier
    return with(scope) { Modifier.weight(1f) }
}

private fun alignOf(size: AlertDialogSize?): TextAlign {
    if (size == AlertDialogSize.Sm) return TextAlign.Center
    return TextAlign.Start
}
