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

package com.davils.kiro.gradle.language

internal object DataText {
    fun difference(values: Map<String, String>, parent: Map<String, String>?): String {
        val inherited = parent.orEmpty()
        val changed = values.filter { (key, value) -> inherited[key] != value }
        val removed = (inherited.keys - values.keys).associateWith { "" }
        return lines((changed + removed).toSortedMap())
    }

    fun lines(values: Map<String, String>): String =
        values.entries.joinToString("") { (key, value) -> "$key=${escaped(value)}\n" }

    private fun escaped(value: String): String = value.replace("\\", "\\\\").replace("\n", "\\n")
}
