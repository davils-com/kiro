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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.ai.artifact.Artifact
import com.davils.kiro.ui.ai.artifact.ArtifactCopyAction
import com.davils.kiro.ui.ai.artifact.ArtifactRegenerateAction
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.content.LocalTextStyle

@Composable
internal fun ArtifactCodeDemo() {
    var version by remember { mutableIntStateOf(1) }
    val code = LocalTextStyle.current.copy(fontFamily = Theme.current.typography.families.mono)
    Column(modifier = Modifier.width(480.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Artifact(
            title = "slugify.kt",
            description = "Version $version",
            actions = {
                ArtifactCopyAction(onClick = {})
                ArtifactRegenerateAction(onClick = { version += 1 })
            },
        ) {
            Text("fun slugify(title: String): String =", style = code)
            Text("    title.lowercase()", style = code)
            Text("""        .replace(Regex("[^a-z0-9]+"), "-")""", style = code)
            Text("        .trim('-')", style = code)
        }
    }
}
