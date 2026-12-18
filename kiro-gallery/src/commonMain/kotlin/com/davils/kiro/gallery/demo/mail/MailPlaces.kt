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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.application.addon.navigation.menu.MenuKey
import com.davils.kiro.application.addon.navigation.menu.menuKey
import com.davils.kiro.application.addon.navigation.outlet.LeaveGuard
import com.davils.kiro.application.addon.navigation.outlet.currentEntry
import com.davils.kiro.application.addon.navigation.route.Destination
import com.davils.kiro.application.addon.navigation.route.ParameterTypes
import com.davils.kiro.application.addon.navigation.route.Presentation
import com.davils.kiro.application.addon.navigation.route.destination
import com.davils.kiro.application.addon.navigation.stack.EntryContext
import com.davils.kiro.application.addon.navigation.stack.PageRouter
import com.davils.kiro.application.addon.navigation.widget.SectionTabs
import com.davils.kiro.application.addon.navigation.window.WindowKind
import com.davils.kiro.application.addon.navigation.window.windowKind
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.text.Text
import kotlinx.coroutines.launch

private const val MAILBOX: String = "mailbox"

private val messageIds: List<Int> = listOf(1, 2, 3)

internal val MailMenu: MenuKey = menuKey(id = "mail")

internal val Inbox: Destination<InboxRoute, PageRouter> = destination(id = "inbox", path = "inbox") {
    decode { InboxRoute }
    title { _ -> "Inbox" }
    controller { context -> context.pages }
    content { pages -> MessageList(pages) }
}

internal val Archive: Destination<ArchiveRoute, Unit> = destination(id = "archive", path = "archive") {
    decode { ArchiveRoute }
    title { _ -> "Archive" }
    content { _ -> MailPage(text = "Nothing is archived yet.") }
}

internal val Message: Destination<MessageRoute, EntryContext<MessageRoute>> =
    destination(id = "message", path = "messages/{id}") {
        val id = parameter(name = "id", type = ParameterTypes.Int)
        encode { route -> set(id, route.id) }
        decode { MessageRoute(id = get(id)) }
        title { route -> "Message ${route.id}" }
        controller { context -> context }
        content { context -> MailPage(text = "This is message ${context.route.id}.") }
    }

internal val Compose: Destination<ComposeRoute, PageRouter> = destination(id = "compose", path = "compose") {
    presentation = Presentation.Dialog
    decode { ComposeRoute }
    title { _ -> "New message" }
    controller { context -> context.pages }
    content { pages ->
        val scope = rememberCoroutineScope()
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("New message")
            Button(onClick = { val _ = scope.launch { val _ = pages.back() } }) { Text("Send") }
        }
    }
}

internal val Draft: Destination<DraftRoute, Unit> = destination(id = "draft", path = "draft") {
    decode { DraftRoute }
    title { _ -> "Draft" }
    content { _ ->
        LeaveGuard()
        MailPage(text = "This draft is not saved.")
    }
}

internal val Mailbox: Destination<MailboxRoute, Unit> = destination(id = MAILBOX, path = MAILBOX) {
    decode { MailboxRoute }
    title { _ -> "Mailbox" }
    sections {
        val _ = section(Inbox, InboxRoute)
        val _ = section(Archive, ArchiveRoute)
    }
    content { _ -> SectionTabs(sections = checkNotNull(currentEntry().sections)) }
}

internal val MailWindow: WindowKind = windowKind(id = "mail") {
    start(Inbox)
    menus(MailMenu)
}

internal val MailboxWindow: WindowKind = windowKind(id = MAILBOX) {
    start(Mailbox)
}

@Composable
private fun MessageList(pages: PageRouter) {
    val scope = rememberCoroutineScope()
    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        messageIds.forEach { id ->
            Button(
                onClick = { val _ = scope.launch { val _ = pages.navigate(Message, MessageRoute(id = id)) } },
                variant = ButtonVariant.Ghost,
            ) { Text("Message $id") }
        }
    }
}

@Composable
private fun MailPage(text: String) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) { Text(text) }
}
