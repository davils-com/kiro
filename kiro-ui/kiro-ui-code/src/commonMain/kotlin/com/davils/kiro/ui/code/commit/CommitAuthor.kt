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
import androidx.compose.ui.graphics.painter.Painter

/**
 * The person who wrote a commit, as a [Commit] shows them.
 *
 * @property name the name of the author.
 * @property avatar the picture of the author, or `null` to show the initials of the name.
 * @since 1.0.0
 */
@Immutable
public class CommitAuthor(
    public val name: String,
    public val avatar: Painter? = null,
) {
    /**
     * Returns a copy of this [CommitAuthor] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(name: String = this.name, avatar: Painter? = this.avatar): CommitAuthor = CommitAuthor(
        name = name,
        avatar = avatar,
    )

    override fun equals(other: Any?): Boolean = other is CommitAuthor && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "CommitAuthor(" +
        "name=$name, " +
        "avatar=${avatar ?: "null"})"

    private fun values(): List<Any?> = listOf(
        name,
        avatar,
    )
}
