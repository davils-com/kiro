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

package com.davils.kiro.translation.core.format

/**
 * How a list is written.
 *
 * Immutable and thread-safe.
 *
 * @property kind what joins the items.
 * @property width how much room the words between them take.
 * @since 1.0.0
 */
public class ListStyle(
    public val kind: ListKind = ListKind.And,
    public val width: FormatWidth = FormatWidth.Long,
) {
    override fun equals(other: Any?): Boolean = other is ListStyle && kind == other.kind && width == other.width

    override fun hashCode(): Int = (kind to width).hashCode()

    override fun toString(): String = "ListStyle(kind=$kind, width=$width)"
}
