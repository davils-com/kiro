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

package com.davils.kiro.ui.markdown.fixture

private val fence: String = "`".repeat(32)

internal fun specExamples(name: String): List<SpecExample> {
    val stream = checkNotNull(SpecExample::class.java.getResourceAsStream("/spec/$name.txt"))
    val text = stream.use { input -> input.readBytes().decodeToString() }
    val parts = text.replace(oldChar = '\u2192', newChar = '\t').split("$fence example")
    return parts.zipWithNext().mapIndexed { index, [before, example] ->
        val body = example.substringAfter('\n').substringBefore("\n$fence")
        val [source, html] = body.split("\n.", limit = 2)
        SpecExample(
            number = index + 1,
            section = before.substringAfterLast("\n# ").substringBefore('\n'),
            markdown = source.removePrefix("\n") + "\n",
            html = html.removePrefix("\n"),
        )
    }
}
