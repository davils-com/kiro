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

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.application.addon.navigation.menu.Badge
import com.davils.kiro.application.addon.navigation.menu.IconKey
import com.davils.kiro.application.addon.navigation.menu.MenuKey
import com.davils.kiro.application.addon.navigation.menu.menuKey
import com.davils.kiro.application.addon.navigation.outlet.LeaveGuard
import com.davils.kiro.application.addon.navigation.outlet.currentEntry
import com.davils.kiro.application.addon.navigation.route.Destination
import com.davils.kiro.application.addon.navigation.route.ParameterTypes
import com.davils.kiro.application.addon.navigation.route.Presentation
import com.davils.kiro.application.addon.navigation.route.destination
import com.davils.kiro.application.addon.navigation.widget.SectionTabs
import com.davils.kiro.application.addon.navigation.window.WindowKind
import com.davils.kiro.application.addon.navigation.window.windowKind
import com.davils.kiro.application.core.controller.NoController
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.docking.layout.DockEdge
import com.davils.kiro.ui.components.text.Text
import kotlinx.coroutines.flow.MutableStateFlow

private const val MAILBOX: String = "mailbox"

internal val MailMenu: MenuKey = menuKey(id = "mail")

internal val EditorMenu: MenuKey = menuKey(id = "editor")

internal val Inbox: Destination<InboxRoute, InboxController> = destination(id = "inbox", path = "inbox") {
    decode { InboxRoute }
    title { _ -> "Inbox" }
    controller { context -> InboxController(context.pages) }
    content { controller -> MessageList(controller) }
}

internal val Archive: Destination<ArchiveRoute, NoController> = destination(id = "archive", path = "archive") {
    decode { ArchiveRoute }
    title { _ -> "Archive" }
    content { _ -> MailPage(text = "Nothing is archived yet.") }
}

internal val Message: Destination<MessageRoute, MessageController> =
    destination(id = "message", path = "messages/{id}") {
        val id = parameter(name = "id", type = ParameterTypes.Int)
        encode { route -> set(id, route.id) }
        decode { MessageRoute(id = get(id)) }
        title { route -> "Message ${route.id}" }
        controller { context -> MessageController(id = context.route.id) }
        content { controller ->
            val state by controller.state.collectAsState()
            MailPage(state.text)
        }
    }

internal val Compose: Destination<ComposeRoute, ComposeController> = destination(id = "compose", path = "compose") {
    presentation = Presentation.Dialog
    decode { ComposeRoute }
    title { _ -> "New message" }
    controller { context -> ComposeController(context.pages) }
    content { controller ->
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("New message")
            Button(onClick = controller::send) { Text("Send") }
        }
    }
}

internal val Draft: Destination<DraftRoute, NoController> = destination(id = "draft", path = "draft") {
    decode { DraftRoute }
    title { _ -> "Draft" }
    content { _ ->
        LeaveGuard()
        MailPage(text = "This draft is not saved.")
    }
}

internal val Mailbox: Destination<MailboxRoute, NoController> = destination(id = MAILBOX, path = MAILBOX) {
    decode { MailboxRoute }
    title { _ -> "Mailbox" }
    sections {
        val _ = section(Inbox, InboxRoute)
        val _ = section(Archive, ArchiveRoute)
    }
    content { _ -> SectionTabs(sections = checkNotNull(currentEntry().sections)) }
}

internal val Contacts: Destination<ContactsRoute, NoController> = destination(id = "contacts", path = "contacts") {
    decode { ContactsRoute }
    title { _ -> "Contacts" }
    content { _ -> MailPage(text = "Nobody is in your contacts yet.") }
    tool { icon = IconKey("users") }
}

internal val Outbox: Destination<OutboxRoute, NoController> = destination(id = "outbox", path = "outbox") {
    decode { OutboxRoute }
    title { _ -> "Outbox" }
    content { _ -> MailPage(text = "Everything is sent.") }
    tool {
        icon = IconKey("send")
        edge = DockEdge.Bottom
        badge = MutableStateFlow(Badge.Count(value = 2))
    }
}

internal val MailWindow: WindowKind<NoController> = windowKind(id = "mail") {
    start(Inbox)
    menus(MailMenu, EditorMenu)
}

internal val WorkspaceWindow: WindowKind<NoController> = windowKind(id = "mail-workspace") {
    start(Inbox)
    menus(MailMenu)
    workspace {
        edges = setOf(DockEdge.End, DockEdge.Bottom)
        isDetachable = false
    }
}

internal val MailboxWindow: WindowKind<NoController> = windowKind(id = MAILBOX) {
    start(Mailbox)
}

@Composable
private fun MessageList(controller: InboxController) {
    val state by controller.state.collectAsState()
    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        state.messages.forEach { id ->
            Button(onClick = { controller.open(id) }, variant = ButtonVariant.Ghost) { Text("Message $id") }
        }
    }
}

@Composable
private fun MailPage(text: String) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) { Text(text) }
}
