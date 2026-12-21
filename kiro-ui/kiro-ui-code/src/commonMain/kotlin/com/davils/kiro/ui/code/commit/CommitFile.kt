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

import androidx.compose.runtime.Immutable

/**
 * A file that a commit changed, as a [Commit] lists it.
 *
 * @property path the path of the file.
 * @property status what the commit did to the file.
 * @property additions how many lines the commit added to the file.
 * @property deletions how many lines the commit deleted from the file.
 * @since 1.0.0
 */
@Immutable
public class CommitFile(
    public val path: String,
    public val status: CommitFileStatus = CommitFileStatus.Modified,
    public val additions: Int = 0,
    public val deletions: Int = 0,
) {
    /**
     * Returns a copy of this [CommitFile] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        path: String = this.path,
        status: CommitFileStatus = this.status,
        additions: Int = this.additions,
        deletions: Int = this.deletions,
    ): CommitFile = CommitFile(
        path = path,
        status = status,
        additions = additions,
        deletions = deletions,
    )

    override fun equals(other: Any?): Boolean = other is CommitFile && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "CommitFile(" +
        "path=$path, " +
        "status=$status, " +
        "additions=$additions, " +
        "deletions=$deletions)"

    private fun values(): List<Any?> = listOf(
        path,
        status,
        additions,
        deletions,
    )
}
