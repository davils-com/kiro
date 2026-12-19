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

package com.davils.kiro.gallery.shell

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.davils.kiro.application.addon.navigation.stack.Entry
import com.davils.kiro.application.addon.navigation.stack.PageRouter
import com.davils.kiro.application.addon.navigation.widget.BackButton
import com.davils.kiro.application.addon.navigation.widget.ForwardButton
import com.davils.kiro.application.addon.shortcut.overview.PendingShortcut
import com.davils.kiro.gallery.navigation.DemoRoute
import com.davils.kiro.gallery.navigation.categoryOrNull
import com.davils.kiro.gallery.texts.GalleryTexts
import com.davils.kiro.ui.components.IconPlacement
import com.davils.kiro.ui.components.breadcrumb.Breadcrumb
import com.davils.kiro.ui.components.breadcrumb.BreadcrumbItem
import com.davils.kiro.ui.components.breadcrumb.BreadcrumbPage
import com.davils.kiro.ui.components.breadcrumb.BreadcrumbSeparator
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonSize
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.sidebar.SidebarTrigger
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.focus.focusRegion
import com.davils.kiro.ui.core.translation.text
import com.davils.kiro.ui.icons.lucide.AppWindow
import com.davils.kiro.ui.icons.lucide.Lucide

@Composable
internal fun GalleryHeader(pages: PageRouter, onNewWindow: () -> Unit) {
    val stack by pages.stack.collectAsState()
    val newWindow = GalleryTexts.shell.newWindow.text()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .focusRegion(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SidebarTrigger()
        BackButton(pages = pages)
        ForwardButton(pages = pages)
        stack.page?.let { entry -> key(entry.id) { Trail(entry) } }
        Spacer(modifier = Modifier.weight(1f))
        PendingShortcut()
        Button(
            onClick = onNewWindow,
            modifier = Modifier.semantics { contentDescription = newWindow },
            variant = ButtonVariant.Ghost,
            size = ButtonSize.Icon,
        ) { Icon(icon = Lucide.AppWindow, placement = IconPlacement.Inline) }
    }
}

@Composable
private fun Trail(entry: Entry) {
    val title by entry.title.collectAsState()
    val route = entry.route as? DemoRoute
    val category = route?.let { found -> categoryOrNull(found.category) }
    Breadcrumb {
        category?.let { found ->
            BreadcrumbItem { Text(found.title.text()) }
            BreadcrumbSeparator()
        }
        BreadcrumbItem { BreadcrumbPage(text = title.text()) }
    }
}
