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

import com.davils.kiro.application.addon.navigation.state.SnapshotRefusal

/**
 * Keeps the record of a [Workspace], such as in a file beside the project of its window, which [workspaceConfiguration]
 * describes for konfig.
 *
 * The workspace saves shortly after each change and once more when its window closes. The record names the links and
 * the titles of the views, so it belongs where only the user can read it. Each call is contained and gets the time of
 * [com.davils.kiro.application.addon.navigation.Timeouts.store]; a call that fails is reported and never keeps the
 * window from opening or closing.
 *
 * @since 1.0.0
 */
public interface WorkspaceStore {
    /**
     * Loads the record that [save] kept last. After a failure the workspace starts empty and saves nothing until its
     * window opens again, so that a record which could not be read is never replaced.
     *
     * @return the record, or `null` if there is none.
     * @since 1.0.0
     */
    public suspend fun load(): WorkspaceRecord?

    /**
     * Keeps [record], replacing what was kept before. A write that is cut off should leave the one before in place.
     *
     * @param record the workspace.
     * @since 1.0.0
     */
    public suspend fun save(record: WorkspaceRecord)

    /**
     * Learns that the loaded record was refused, before the first [save] replaces it. Put it aside here to keep it, and
     * tell the user. The workspace starts empty.
     *
     * @param record the refused record.
     * @param refusal why it was refused.
     * @since 1.0.0
     */
    public suspend fun refused(record: WorkspaceRecord, refusal: SnapshotRefusal) {}
}
