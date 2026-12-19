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

package com.davils.kiro.gallery.page

import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.application.addon.navigation.stack.PageRouter
import com.davils.kiro.gallery.navigation.openHome
import com.davils.kiro.gallery.texts.GalleryTexts
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.empty.Empty
import com.davils.kiro.ui.components.empty.EmptyContent
import com.davils.kiro.ui.components.empty.EmptyDescription
import com.davils.kiro.ui.components.empty.EmptyHeader
import com.davils.kiro.ui.components.empty.EmptyMedia
import com.davils.kiro.ui.components.empty.EmptyMediaVariant
import com.davils.kiro.ui.components.empty.EmptyTitle
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.translation.text
import com.davils.kiro.ui.icons.Icon
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.SearchX
import kotlinx.coroutines.launch

@Composable
internal fun MissingScreen(pages: PageRouter) {
    val scope = rememberCoroutineScope()
    ScreenFrame {
        Empty(modifier = Modifier.widthIn(max = 480.dp)) {
            EmptyHeader {
                EmptyMedia(variant = EmptyMediaVariant.Icon) { Icon(icon = Lucide.SearchX, contentDescription = null) }
                EmptyTitle(text = GalleryTexts.missing.title.text())
                EmptyDescription(text = GalleryTexts.missing.description.text())
            }
            EmptyContent {
                Button(onClick = { val _ = scope.launch { val _ = pages.openHome() } }) {
                    Text(GalleryTexts.missing.action.text())
                }
            }
        }
    }
}
