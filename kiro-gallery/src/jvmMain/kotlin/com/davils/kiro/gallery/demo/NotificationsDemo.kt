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
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.application.addon.desktop.Desktop
import com.davils.kiro.application.addon.desktop.notification.Notification
import com.davils.kiro.application.addon.desktop.notification.Notifications
import com.davils.kiro.application.addon.desktop.notification.SentNotification
import com.davils.kiro.application.addon.desktop.notification.notification
import com.davils.kiro.application.addon.navigation.ui.LocalApplication
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.text.Text
import com.davils.kore.core.outcome.fold
import com.davils.kore.core.outcome.getOrNull
import kotlinx.coroutines.launch

@Composable
internal fun NotificationsDemo() {
    val desktop = LocalApplication.current?.run { host.addons.find(Desktop) } ?: return
    val notifications = desktop.notifications
    var last by remember { mutableStateOf("Nothing was sent yet.") }
    Column(modifier = Modifier.width(420.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Controls(notifications = notifications, onResult = { result -> last = result })
        Route(notifications)
        Text(last)
    }
}

@Composable
private fun Controls(notifications: Notifications, onResult: (String) -> Unit) {
    val scope = rememberCoroutineScope()
    var sent by remember { mutableStateOf<SentNotification?>(null) }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(
            onClick = {
                val _ = scope.launch {
                    val result = notifications.send(exportDone(onOpen = { onResult("Opened the file") }))
                    sent = result.getOrNull()
                    onResult(result.fold(onSuccess = { found -> "$found" }, onFailure = { refusal -> "$refusal" }))
                }
            },
        ) { Text("Notify") }
        Button(
            onClick = { val _ = scope.launch { sent?.withdraw() } },
            enabled = sent != null,
            variant = ButtonVariant.Outline,
        ) { Text("Withdraw") }
    }
}

@Composable
private fun Route(notifications: Notifications) {
    val availability by notifications.availability.collectAsState()
    val reason = availability.obstacle?.let { obstacle -> ", because of $obstacle" }
    Text("Notifications go to ${availability.route}${reason.orEmpty()}")
}

private fun exportDone(onOpen: () -> Unit): Notification = notification("The export is ready") {
    message("12 pages were written. Click to return to the gallery.")
    tag = "export"
    action(id = "open", label = "Open") {
        show()
        onOpen()
    }
}
