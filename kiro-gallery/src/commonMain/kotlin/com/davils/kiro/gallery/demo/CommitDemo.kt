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

@Composable
internal fun CommitDemo() {
    Commit(
        hash = "9f2c41e7b3a05d6c8e1f4a7b2c9d0e3f5a6b7c8d",
        message = "fix(terminal): keep the scroll position while reading",
        modifier = Modifier.width(480.dp),
        author = CommitAuthor(name = "Mara Lindqvist"),
        time = "2 hours ago",
    )
}
