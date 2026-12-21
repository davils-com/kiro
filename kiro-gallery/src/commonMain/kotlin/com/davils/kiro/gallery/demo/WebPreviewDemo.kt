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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.code.webpreview.WebPreview
import com.davils.kiro.ui.code.webpreview.WebPreviewState
import com.davils.kiro.ui.code.webpreview.rememberWebPreviewState
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.text.Text

private const val SITE: String = "https://shop.example.com"

private val pages = mapOf(
    SITE to "Welcome to the shop",
    "$SITE/pricing" to "Plans start at 9 € a month",
    "$SITE/contact" to "Write to hello@example.com",
)

@Composable
internal fun WebPreviewDemo() {
    val state = rememberWebPreviewState(initialUrl = SITE)
    WebPreview(state = state, modifier = Modifier.width(560.dp)) { url -> ShopPage(url = url, state = state) }
}

@Composable
private fun ShopPage(url: String, state: WebPreviewState) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(text = pages[url] ?: "404: nothing at $url")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            pages.keys.forEach { page ->
                Button(onClick = { state.navigate(page) }, variant = ButtonVariant.Link) {
                    Text(text = page.removePrefix(SITE).ifEmpty { "/" })
                }
            }
        }
    }
}
