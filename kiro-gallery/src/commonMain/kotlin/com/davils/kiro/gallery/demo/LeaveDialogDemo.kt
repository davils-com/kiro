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

package com.davils.kiro.gallery.demo

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.application.addon.navigation.outlet.LeaveDialog
import com.davils.kiro.application.addon.navigation.outlet.Outlet
import com.davils.kiro.gallery.demo.mail.Draft
import com.davils.kiro.gallery.demo.mail.DraftRoute
import com.davils.kiro.gallery.demo.mail.MailDesk
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.text.Text
import kotlinx.coroutines.launch

@Composable
internal fun LeaveDialogDemo() {
    MailDesk { _, window ->
        val scope = rememberCoroutineScope()
        val pages = window.pages
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { scope.launch { pages.navigate(Draft, DraftRoute) } }) { Text("Open draft") }
                Button(onClick = { scope.launch { pages.back() } }, variant = ButtonVariant.Outline) { Text("Back") }
            }
            Outlet(
                pages = pages,
                modifier = Modifier.fillMaxWidth().weight(1f),
                leaveDialog = { request, confirmation ->
                    LeaveDialog(
                        request = request,
                        onLeave = confirmation::confirm,
                        onStay = confirmation::cancel,
                        title = { _ -> "Discard the draft?" },
                    )
                },
            )
        }
    }
}
