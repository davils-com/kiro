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

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.davils.kiro.application.addon.navigation.widget.SectionTabs
import com.davils.kiro.gallery.demo.mail.MailDesk
import com.davils.kiro.gallery.demo.mail.MailboxWindow

@Composable
internal fun SectionTabsDemo() {
    MailDesk(kind = MailboxWindow) { _, window ->
        val stack by window.pages.stack.collectAsState()
        stack.page?.sections?.let { sections -> SectionTabs(sections = sections, modifier = Modifier.fillMaxSize()) }
    }
}
