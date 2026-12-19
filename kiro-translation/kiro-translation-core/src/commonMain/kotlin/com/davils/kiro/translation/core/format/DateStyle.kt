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
 * How a date is shown.
 *
 * Immutable and thread-safe.
 *
 * @property fields the parts of the date.
 * @property length how long it is written.
 * @since 1.0.0
 */
public class DateStyle(
    public val fields: DateFields = DateFields.YearMonthDay,
    public val length: DateLength = DateLength.Medium,
) {
    override fun equals(other: Any?): Boolean = other is DateStyle && fields == other.fields && length == other.length

    override fun hashCode(): Int = (fields to length).hashCode()

    override fun toString(): String = "DateStyle(fields=$fields, length=$length)"
}
