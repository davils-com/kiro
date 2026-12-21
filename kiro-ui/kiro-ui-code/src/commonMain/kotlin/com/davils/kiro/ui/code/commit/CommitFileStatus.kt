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

package com.davils.kiro.ui.code.commit

/**
 * What a commit did to a file, which a [Commit] shows as an icon in the color of the change.
 *
 * @since 1.0.0
 */
public enum class CommitFileStatus {
    /**
     * The commit created the file.
     *
     * @since 1.0.0
     */
    Added,

    /**
     * The commit changed the file.
     *
     * @since 1.0.0
     */
    Modified,

    /**
     * The commit deleted the file.
     *
     * @since 1.0.0
     */
    Deleted,

    /**
     * The commit moved the file to another path.
     *
     * @since 1.0.0
     */
    Renamed,
}
