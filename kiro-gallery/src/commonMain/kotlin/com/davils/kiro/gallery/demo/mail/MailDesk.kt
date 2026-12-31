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

package com.davils.kiro.gallery.demo.mail

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.application.addon.navigation.NavigationBuilder
import com.davils.kiro.application.addon.navigation.Router
import com.davils.kiro.application.addon.navigation.menu.IconKey
import com.davils.kiro.application.addon.navigation.window.WindowHandle
import com.davils.kiro.application.addon.navigation.window.WindowKind
import com.davils.kiro.gallery.navigation.rememberRouter

@Composable
internal fun MailDesk(
    kind: WindowKind<*> = MailWindow,
    content: @Composable (router: Router, window: WindowHandle) -> Unit,
) {
    val router = rememberRouter { mail(kind) } ?: return
    val windows by router.windows.windows.collectAsState()
    val window = windows.firstOrNull() ?: return
    Box(modifier = Modifier.size(width = 720.dp, height = 400.dp)) { content(router, window) }
}

private fun NavigationBuilder.mail(kind: WindowKind<*>) {
    windows(kind)
    destinations(Inbox, Archive, Message, Compose, Draft, Mailbox, Contacts, Outbox)
    menu(MailMenu) {
        item(Inbox, label = "Inbox", icon = IconKey("inbox"))
        item(Archive, label = "Archive", icon = IconKey("archive"))
        item(Mailbox, label = "Mailbox", icon = IconKey("mail"))
        separator()
        group(label = "Write", icon = IconKey("pen-line")) {
            item(Compose, label = "New message", icon = IconKey("send"))
            item(Draft, label = "Draft", icon = IconKey("pencil"))
        }
    }
    editorMenu()
}
