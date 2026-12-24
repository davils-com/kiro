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

package com.davils.kiro.ui.web.view

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.davils.kiro.platform.web.address.WebOrigin
import com.davils.kiro.platform.web.page.WebDialog
import com.davils.kiro.platform.web.page.WebDialogKind
import com.davils.kiro.translation.core.message.Message
import com.davils.kiro.ui.components.alertdialog.AlertDialog
import com.davils.kiro.ui.components.alertdialog.AlertDialogAction
import com.davils.kiro.ui.components.alertdialog.AlertDialogCancel
import com.davils.kiro.ui.components.alertdialog.AlertDialogDescription
import com.davils.kiro.ui.components.alertdialog.AlertDialogFooter
import com.davils.kiro.ui.components.alertdialog.AlertDialogHeader
import com.davils.kiro.ui.components.alertdialog.AlertDialogStyle
import com.davils.kiro.ui.components.alertdialog.AlertDialogTitle
import com.davils.kiro.ui.components.alertdialog.alertDialogStyle
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.input.Input
import com.davils.kiro.ui.components.scrollarea.ScrollArea
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.focus.initialFocus
import com.davils.kiro.ui.web.texts.WebTexts
import com.davils.kiro.ui.web.theme

/**
 * Asks what a page asks through `alert`, `confirm` or `prompt`, in the look of the application but with the origin of
 * the page in the title, so nobody takes the question for one of the application. A page that asks again can be told
 * to stop. A long question scrolls, by the keyboard as well, while the answers stay in sight.
 *
 * @param dialog what the page asks.
 * @param modifier the modifier of the dialog.
 * @param style the look of the dialog.
 * @since 1.0.0
 */
@Composable
public fun WebDialogView(
    dialog: WebDialog,
    modifier: Modifier = Modifier,
    style: AlertDialogStyle = alertDialogStyle(),
) {
    val texts = WebTexts.dialog
    val formats = theme.formats
    val title = titleOf(dialog.origin).text(formats)
    var answer by remember(dialog) { mutableStateOf(dialog.suggestion) }
    AlertDialog(open = true, onOpenChange = { dialog.dismiss() }, modifier = modifier, style = style) {
        AlertDialogHeader(modifier = Modifier.weight(weight = 1f, fill = false)) {
            AlertDialogTitle(title)
            ScrollArea(label = title) { AlertDialogDescription(dialog.text) }
        }
        if (dialog.kind == WebDialogKind.Input) {
            val name = texts.answer.text(formats)
            Input(
                value = answer,
                onValueChange = { typed -> answer = typed },
                modifier = Modifier.initialFocus().semantics { contentDescription = name },
            )
        }
        if (dialog.isRepeated) {
            Button(onClick = dialog::silence, variant = ButtonVariant.Outline) { Text(texts.silence.text(formats)) }
        }
        AlertDialogFooter {
            if (dialog.kind != WebDialogKind.Message) {
                AlertDialogCancel(onClick = dialog::dismiss) { Text(texts.cancel.text(formats)) }
            }
            AlertDialogAction(onClick = { dialog.accept(answer) }) { Text(texts.accept.text(formats)) }
        }
    }
}

private fun titleOf(origin: WebOrigin?): Message {
    val texts = WebTexts.dialog
    val asking = origin?.takeUnless { place -> place == WebOrigin.Text } ?: return texts.titleUnknown
    return texts.title.takeIf { asking == WebOrigin.Application } ?: texts.titleOf(origin = asking.toString())
}
