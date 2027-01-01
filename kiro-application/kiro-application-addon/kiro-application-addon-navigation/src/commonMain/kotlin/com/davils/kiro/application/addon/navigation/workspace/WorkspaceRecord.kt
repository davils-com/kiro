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

package com.davils.kiro.application.addon.navigation.workspace

import com.davils.kiro.application.addon.navigation.Limits
import com.davils.kiro.application.addon.navigation.state.SnapshotRefusal
import com.davils.kiro.application.addon.navigation.workspace.internal.WorkspaceText
import com.davils.kiro.application.addon.navigation.workspace.internal.record.AreaRecord
import com.davils.kiro.application.addon.navigation.workspace.internal.record.EdgeRecord
import com.davils.kiro.application.addon.navigation.workspace.internal.record.PanelRecord
import com.davils.kiro.application.addon.navigation.workspace.internal.record.ViewRecord
import com.davils.kiro.application.addon.navigation.workspace.internal.record.WindowRecord
import com.davils.konfig.core.ConfigDefinition
import com.davils.konfig.core.configuration
import com.davils.kore.core.outcome.Outcome
import kotlinx.serialization.Serializable

/**
 * The configuration `workspace` of konfig, version 1: a [WorkspaceRecord] in `workspace.yaml`.
 *
 * @since 1.0.0
 */
public val workspaceConfiguration: ConfigDefinition<WorkspaceRecord> = configuration("workspace")

/**
 * What a [Workspace] keeps between two starts: its views with their links and titles, how they are arranged, and the
 * windows that hold some of them. It is made to be kept as it is; only a [Workspace] knows what it means.
 *
 * Immutable and thread-safe.
 *
 * @since 1.0.0
 */
@Serializable
public class WorkspaceRecord internal constructor(
    internal val views: List<ViewRecord> = emptyList(),
    internal val homes: Map<String, EdgeRecord> = emptyMap(),
    internal val edges: Map<EdgeRecord, Int> = emptyMap(),
    internal val panels: List<PanelRecord> = emptyList(),
    internal val main: List<AreaRecord> = emptyList(),
    internal val windows: List<WindowRecord> = emptyList(),
) {
    /**
     * Compares everything that is kept.
     *
     * @param other the object to compare with.
     * @return whether [other] keeps the same workspace.
     * @since 1.0.0
     */
    override fun equals(other: Any?): Boolean = other is WorkspaceRecord && other.values() == values()

    /**
     * Hashes everything that is kept.
     *
     * @return the hash code.
     * @since 1.0.0
     */
    override fun hashCode(): Int = values().hashCode()

    /**
     * Shows how much is kept, never a link or a title.
     *
     * @return the record as text.
     * @since 1.0.0
     */
    override fun toString(): String =
        "WorkspaceRecord(views=${views.size}, panels=${panels.size}, windows=${windows.size})"

    private fun values(): List<Any> = listOf(views, homes, edges, panels, main, windows)

    /**
     * Holds the empty record and reads the form before konfig.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * A workspace without a view.
         *
         * @since 1.0.0
         */
        public val EMPTY: WorkspaceRecord = WorkspaceRecord()

        /**
         * Reads a text that starts with `kiro-workspace 1`, as a workspace was kept before it became a configuration.
         * An application that kept such texts reads them once and saves the record from then on.
         *
         * @param text the text, at most [Limits.MAX_WORKSPACE_LENGTH] characters.
         * @return the record, or why the text is refused.
         * @since 1.0.0
         */
        public fun parse(text: String): Outcome<WorkspaceRecord, SnapshotRefusal> = WorkspaceText.read(text)
    }
}
