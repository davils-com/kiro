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
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.avatar.Avatar
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonSize
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.item.Item
import com.davils.kiro.ui.components.item.ItemContent
import com.davils.kiro.ui.components.item.ItemDescription
import com.davils.kiro.ui.components.item.ItemMedia
import com.davils.kiro.ui.components.item.ItemTitle
import com.davils.kiro.ui.components.skeleton.SkeletonListItem
import com.davils.kiro.ui.components.text.Text

@Composable
internal fun SkeletonLoadingDemo() {
    var isLoading by remember { mutableStateOf(true) }
    Column(modifier = Modifier.width(320.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        if (isLoading) SkeletonListItem()
        if (!isLoading) Profile()
        Button(onClick = { isLoading = !isLoading }, variant = ButtonVariant.Outline, size = ButtonSize.Sm) {
            Text("Show the content".takeIf { isLoading } ?: "Show the skeleton")
        }
    }
}

@Composable
private fun Profile() {
    Item {
        ItemMedia { Avatar { Text("AL") } }
        ItemContent {
            ItemTitle(text = "Ada Lovelace")
            ItemDescription(text = "ada@example.com")
        }
    }
}
