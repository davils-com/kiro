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
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.code.commit.Commit
import com.davils.kiro.ui.code.commit.CommitAuthor
import com.davils.kiro.ui.code.commit.CommitFile
import com.davils.kiro.ui.code.commit.CommitFileStatus
import com.davils.kiro.ui.code.disclosure.rememberDisclosureState

@Composable
internal fun CommitFilesDemo() {
    Commit(
        hash = "4b7d09a1c2e3f4a5b6c7d8e9f0a1b2c3d4e5f6a7",
        message = "feat(editor): indent the selection with Tab",
        modifier = Modifier.width(480.dp),
        author = CommitAuthor(name = "Jonas Weber"),
        time = "Yesterday",
        files = listOf(
            CommitFile(path = "editor/CodeEditor.kt", additions = 42, deletions = 7),
            CommitFile(path = "editor/Indentation.kt", status = CommitFileStatus.Added, additions = 96),
            CommitFile(path = "editor/TabKey.kt", status = CommitFileStatus.Deleted, deletions = 31),
            CommitFile(path = "editor/EditorKeys.kt", status = CommitFileStatus.Renamed),
        ),
        filesState = rememberDisclosureState(isInitiallyExpanded = true),
    )
}
