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

@file:OptIn(DavilsInternal::class)

package com.davils.kiro.application.addon.navigation.route

import com.davils.kiro.application.addon.navigation.Limits
import com.davils.kiro.application.addon.navigation.route.internal.TemplateSegment
import com.davils.kiro.application.addon.navigation.route.internal.placeholderNamesOf
import com.davils.kiro.application.addon.navigation.route.internal.templateSegmentsOf
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.collection.immutableList
import com.davils.kore.core.text.SafeText

/**
 * The path of a destination, such as `servers/{id}`: segments joined by `/`, each a literal or a placeholder of a
 * path parameter. The empty template is the root.
 *
 * The grammar is strict: no leading or trailing `/`, no empty segment, a literal only of the lower-case letters,
 * digits, `-`, `.`, `_` and `~` and never `.` or `..`, a placeholder `{name}` filling a whole segment with a name in
 * lower case of at most [Limits.MAX_NAME_LENGTH] characters, each name once, at most [Limits.MAX_PATH_LENGTH]
 * characters and [Limits.MAX_PATH_SEGMENTS] segments. A literal matches a segment of a link only exactly.
 *
 * Immutable and thread-safe. A template is a constant of the application, so its `toString` shows it.
 *
 * @property text the template as it was written.
 * @since 1.0.0
 */
public class PathTemplate private constructor(public val text: String) {
    internal val segments: List<TemplateSegment> = segmentsOf(text)

    /**
     * The names of the placeholders, in the order of the template.
     *
     * @since 1.0.0
     */
    public val parameterNames: List<String> = placeholderNamesOf(segments).immutableList()

    internal val shape: String = segments.joinToString(separator = "/") { segment -> segment.shape }

    internal fun match(values: List<String>): Map<String, String>? {
        if (values.size != segments.size) return null
        val matched = LinkedHashMap<String, String>()
        val pairs = segments.zip(values)
        val isMatch = pairs.all { [segment, value] -> bind(segment = segment, value = value, into = matched) }
        return matched.takeIf { isMatch }
    }

    internal fun fill(values: Map<String, String>): List<String>? {
        val filled = segments.map { segment -> valueOf(segment = segment, values = values) }
        val complete = filled.filterNotNull()
        return complete.takeIf { complete.size == filled.size }
    }

    /**
     * Compares the text of the templates.
     *
     * @param other the object to compare with.
     * @return whether [other] is a template of the same text.
     * @since 1.0.0
     */
    override fun equals(other: Any?): Boolean = other is PathTemplate && other.text == text

    /**
     * Hashes the text of the template.
     *
     * @return the hash code.
     * @since 1.0.0
     */
    override fun hashCode(): Int = text.hashCode()

    /**
     * Shows the template.
     *
     * @return the template as text.
     * @since 1.0.0
     */
    override fun toString(): String = "PathTemplate(/$text)"

    /**
     * Parses path templates.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The template of the root, which has no segment.
         *
         * @since 1.0.0
         */
        public val ROOT: PathTemplate = PathTemplate(text = "")

        /**
         * Parses [text] as a template.
         *
         * @param text the template, which may contain anything; its length is checked first.
         * @return the template, or `null` if [text] breaks the grammar or a limit.
         * @since 1.0.0
         */
        public fun parseOrNull(text: String): PathTemplate? {
            val isValid = templateSegmentsOf(text) != null
            return PathTemplate(text = text).takeIf { isValid }
        }

        /**
         * Parses [text] as a template.
         *
         * @param text the template, which may contain anything; its length is checked first.
         * @return the template.
         * @throws IllegalArgumentException if [text] breaks the grammar or a limit; the message shows [text] escaped
         *   and shortened.
         * @since 1.0.0
         */
        public fun parse(text: String): PathTemplate = requireNotNull(parseOrNull(text)) {
            "${SafeText.quoted(text)} is no path template such as servers/{id}"
        }

        private fun segmentsOf(text: String): List<TemplateSegment> {
            val segments = templateSegmentsOf(text).orEmpty()
            return segments.immutableList()
        }

        private fun bind(segment: TemplateSegment, value: String, into: MutableMap<String, String>): Boolean =
            when (segment) {
                is TemplateSegment.Literal -> segment.text == value
                is TemplateSegment.Placeholder -> placed(name = segment.name, value = value, into = into)
            }

        private fun placed(name: String, value: String, into: MutableMap<String, String>): Boolean {
            into[name] = value
            return true
        }

        private fun valueOf(segment: TemplateSegment, values: Map<String, String>): String? = when (segment) {
            is TemplateSegment.Literal -> segment.text
            is TemplateSegment.Placeholder -> values[segment.name]
        }
    }
}
