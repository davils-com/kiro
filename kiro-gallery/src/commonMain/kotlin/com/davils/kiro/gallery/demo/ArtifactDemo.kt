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
import com.davils.kiro.ui.ai.artifact.Artifact
import com.davils.kiro.ui.ai.artifact.ArtifactCloseAction
import com.davils.kiro.ui.ai.artifact.ArtifactCopyAction
import com.davils.kiro.ui.ai.artifact.ArtifactDownloadAction
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.text.Text

@Composable
internal fun ArtifactDemo() {
    var isOpen by remember { mutableStateOf(true) }
    var status by remember { mutableStateOf("Nothing copied yet") }
    Column(modifier = Modifier.width(480.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (isOpen) {
            Artifact(
                title = "Release notes 4.2",
                description = "Drafted from 18 merged pull requests",
                actions = {
                    ArtifactCopyAction(onClick = { status = "Copied the release notes" })
                    ArtifactDownloadAction(onClick = { status = "Saved release-notes-4.2.md" })
                    ArtifactCloseAction(onClick = { isOpen = false })
                },
            ) {
                Text("Highlights")
                Text("• Faster start-up on large workspaces")
                Text("• Offline mode for the mobile app")
                Text("• Two-factor sign-in for every team")
            }
        }
        if (!isOpen) Button(onClick = { isOpen = true }) { Text("Show the release notes") }
        Text(status)
    }
}
