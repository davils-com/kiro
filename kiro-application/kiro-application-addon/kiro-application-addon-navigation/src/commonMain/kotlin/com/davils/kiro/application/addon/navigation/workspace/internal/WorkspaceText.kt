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

package com.davils.kiro.application.addon.navigation.workspace.internal

import com.davils.kiro.application.addon.navigation.Limits
import com.davils.kiro.application.addon.navigation.state.SnapshotRefusal
import com.davils.kiro.application.addon.navigation.workspace.WorkspaceRecord
import com.davils.kore.core.outcome.Outcome

internal object WorkspaceText {
    const val VIEW: String = "view"
    const val LINK: String = "link"
    const val HOME: String = "home"
    const val SIZE: String = "size"
    const val PANEL: String = "panel"
    const val MAIN: String = "main"
    const val WINDOW: String = "window"
    const val SPLIT: String = "split"
    const val GROUP: String = "group"
    const val MAXIMIZED: String = "maximized"
    const val FLOATING: String = "floating"
    const val NONE: String = "-"
    private const val MAGIC: String = "kiro-workspace "
    private const val VERSION: Int = 1
    private const val NEWLINE: String = "\n"

    fun read(text: String): Outcome<WorkspaceRecord, SnapshotRefusal> {
        val isTooLarge = text.length > Limits.MAX_WORKSPACE_LENGTH
        val header = text.substringBefore(NEWLINE)
        val refusal = SnapshotRefusal.TooLarge.takeIf { isTooLarge }
            ?: SnapshotRefusal.Malformed.takeUnless { header.startsWith(MAGIC) }
            ?: SnapshotRefusal.UnsupportedVersion.takeIf { header != MAGIC + VERSION }
        val lines = text.split(NEWLINE).drop(1)
        return refusal?.let { found -> Outcome.Failure(found) } ?: WorkspaceReader(lines).read()
    }
}
