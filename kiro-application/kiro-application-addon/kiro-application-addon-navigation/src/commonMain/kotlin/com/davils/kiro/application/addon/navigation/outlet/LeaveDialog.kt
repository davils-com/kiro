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

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.davils.kiro.application.addon.navigation.guard.LeaveReason
import com.davils.kiro.application.addon.navigation.guard.LeaveRequest
import com.davils.kiro.application.addon.navigation.outlet.internal.Latch
import com.davils.kiro.application.addon.navigation.texts.NavigationTexts
import com.davils.kiro.translation.core.message.Message
import com.davils.kiro.ui.components.alertdialog.AlertDialog
import com.davils.kiro.ui.components.alertdialog.AlertDialogAction
import com.davils.kiro.ui.components.alertdialog.AlertDialogCancel
import com.davils.kiro.ui.components.alertdialog.AlertDialogDescription
import com.davils.kiro.ui.components.alertdialog.AlertDialogFooter
import com.davils.kiro.ui.components.alertdialog.AlertDialogHeader
import com.davils.kiro.ui.components.alertdialog.AlertDialogTitle
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.translation.LocalFormats
import com.davils.kiro.ui.core.translation.text

/**
 * The dialog that asks whether an entry may be closed, which an [Outlet] shows for the pending question of its
 * `LeaveConfirmation`. Escape and the stay button answer [onStay]; nothing leaves without [onLeave].
 *
 * @param request the pending question, or `null` while none is pending, so that the dialog can play its exit.
 * @param onLeave answers the question with leave.
 * @param onStay answers the question with stay.
 * @param modifier the modifier of the dialog.
 * @param title the title for a question.
 * @param description the description for a question.
 * @param style the look of the dialog and the texts of its buttons.
 * @since 1.0.0
 */
@Composable
public fun LeaveDialog(
    request: LeaveRequest?,
    onLeave: () -> Unit,
    onStay: () -> Unit,
    modifier: Modifier = Modifier,
    title: (request: LeaveRequest) -> String = leaveTitles(),
    description: (request: LeaveRequest) -> String = leaveDescriptions(),
    style: LeaveDialogStyle = leaveDialogStyle(),
) {
    val latch = remember { Latch<LeaveRequest>() }
    val shown = latch.of(request) ?: return
    AlertDialog(
        open = request != null,
        onOpenChange = { open -> if (!open) onStay() },
        modifier = modifier,
        size = style.size,
        style = style.dialog,
    ) {
        AlertDialogHeader {
            AlertDialogTitle(text = title(shown))
            AlertDialogDescription(text = description(shown))
        }
        AlertDialogFooter {
            AlertDialogCancel(onClick = onStay, variant = style.stayVariant) { Text(style.stayLabel) }
            AlertDialogAction(onClick = onLeave, variant = style.leaveVariant) { Text(style.leaveLabel) }
        }
    }
}

@Composable
private fun leaveTitles(): (request: LeaveRequest) -> String {
    val formats = LocalFormats.current
    return { request -> leaveTitleOf(request.reason).text(formats) }
}

@Composable
private fun leaveDescriptions(): (request: LeaveRequest) -> String {
    val description = NavigationTexts.leave.description.text()
    return { _ -> description }
}

private fun leaveTitleOf(reason: LeaveReason): Message = when (reason) {
    LeaveReason.CloseView -> NavigationTexts.leave.view

    LeaveReason.CloseWindow -> NavigationTexts.leave.window

    LeaveReason.Exit -> NavigationTexts.leave.application

    LeaveReason.Navigate,
    LeaveReason.Back,
    LeaveReason.Cover,
    LeaveReason.Revoked,
    LeaveReason.Withdrawn,
    LeaveReason.Abandoned,
    LeaveReason.Condition,
    LeaveReason.Overflow,
    -> NavigationTexts.leave.page
}
