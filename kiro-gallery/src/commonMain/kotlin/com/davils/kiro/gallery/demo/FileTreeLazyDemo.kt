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

import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.data.TreeNode
import com.davils.kiro.ui.data.filetree.FileTree
import com.davils.kiro.ui.data.rememberTreeState
import kotlinx.coroutines.delay

private val folders: Map<String, List<String>> = mapOf(
    "assets" to listOf("logo.svg", "banner.png", "fonts.css"),
    "migrations" to listOf("0001_users.sql", "0002_orders.sql"),
)

@Composable
internal fun FileTreeLazyDemo() {
    val state = rememberTreeState()
    var loaded by remember { mutableStateOf(emptyMap<String, List<String>>()) }
    LaunchedEffect(key1 = state.expanded) {
        val waiting = state.expanded.filter { folder -> folder !in loaded }
        if (waiting.isNotEmpty()) delay(timeMillis = 600)
        loaded = loaded + waiting.associateWith { folder -> folders[folder].orEmpty() }
    }
    val nodes = folders.keys.map { folder ->
        val files = loaded[folder].orEmpty().map { file -> TreeNode(id = "$folder/$file", label = file) }
        TreeNode(id = folder, label = folder, children = files, isBranch = true)
    }
    FileTree(nodes = nodes, state = state, modifier = Modifier.width(260.dp))
}
