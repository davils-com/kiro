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
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.code.commit.Commit
import com.davils.kiro.ui.code.commit.CommitAuthor
import com.davils.kiro.ui.code.commit.CommitFile
import com.davils.kiro.ui.code.commit.CommitFileStatus

@Composable
internal fun CommitHistoryDemo() {
    val mara = CommitAuthor(name = "Mara Lindqvist")
    Column(modifier = Modifier.width(480.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Commit(
            hash = "c81e728d9d4c2f636f067f89cc14862c1a2b3c4d",
            message = "docs: describe the highlighter seam",
            author = mara,
            time = "10 minutes ago",
            files = listOf(CommitFile(path = "README.md", additions = 18, deletions = 2)),
        )
        Commit(
            hash = "eccbc87e4b5ce2fe28308fd9f2a7baf35e6f7a8b",
            message = "test(ansi): cover bright colors and resets",
            author = mara,
            time = "1 hour ago",
            files = listOf(CommitFile(path = "AnsiParserTest.kt", status = CommitFileStatus.Added, additions = 64)),
        )
        Commit(
            hash = "a87ff679a2f3e71d9181a67b7542122c9c0d1e2f",
            message = "chore: update the Gradle wrapper",
            author = CommitAuthor(name = "release-bot"),
            time = "3 days ago",
        )
    }
}
