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

package com.davils.kiro.ui.data.filetree

/**
 * The state of a file in a version control system, which a [FileTree] shows as a letter behind its name.
 *
 * The states are open: implement this interface for a state of your own and give it a mark in the
 * [FileTreeStyle.marks] of your style.
 *
 * @since 1.0.0
 */
public interface FileStatus {
    /**
     * The file is new, shown as A.
     *
     * @since 1.0.0
     */
    public data object Added : FileStatus

    /**
     * The file was changed, shown as M.
     *
     * @since 1.0.0
     */
    public data object Modified : FileStatus

    /**
     * The file was deleted, shown as D.
     *
     * @since 1.0.0
     */
    public data object Deleted : FileStatus

    /**
     * The file was renamed or moved, shown as R.
     *
     * @since 1.0.0
     */
    public data object Renamed : FileStatus

    /**
     * The file is not tracked yet, shown as U.
     *
     * @since 1.0.0
     */
    public data object Untracked : FileStatus
}
