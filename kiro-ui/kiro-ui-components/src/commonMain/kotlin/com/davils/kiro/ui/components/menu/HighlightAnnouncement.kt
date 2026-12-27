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

package com.davils.kiro.ui.components.menu

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import com.davils.kiro.ui.core.accessibility.LocalAnnouncer
import com.davils.kiro.ui.core.accessibility.Urgency

@Composable
internal fun HighlightAnnouncement(controller: MenuController) {
    val entry = controller.highlighted?.let(controller.entries::getOrNull) as? MenuEntry.Interactive
    HighlightAnnouncement(text = entry?.label, isPointed = controller.isPointed, subject = controller.highlightedKey)
}

@Composable
internal fun HighlightAnnouncement(text: String?, isPointed: Boolean, subject: Any? = null) {
    val announcer = LocalAnnouncer.current
    LaunchedEffect(key1 = text, key2 = isPointed, key3 = subject) {
        if (!isPointed) text?.let { label -> announcer.announce(text = label, urgency = Urgency.Assertive) }
    }
}
