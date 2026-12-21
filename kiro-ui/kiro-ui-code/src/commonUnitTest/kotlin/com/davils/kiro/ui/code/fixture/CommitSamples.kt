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

package com.davils.kiro.ui.code.fixture

import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.code.commit.CommitAuthor
import com.davils.kiro.ui.code.commit.CommitFile
import com.davils.kiro.ui.code.commit.CommitStyles
import com.davils.kiro.ui.code.environment.EnvironmentVariable
import com.davils.kiro.ui.code.environment.EnvironmentVariablesStyles
import com.davils.kiro.ui.core.Theme

internal fun commitSamples(theme: Theme): List<ValueSample> {
    val style = CommitStyles.Default.resolve(theme)
    val author = CommitAuthor(name = "Nils Jäkel")
    val file = CommitFile(path = "README.md")
    return listOf(
        ValueSample(name = "CommitStyle", value = style, copy = style.copy(), changed = style.copy(gap = 1.dp)),
        ValueSample(name = "CommitAuthor", value = author, copy = author.copy(), changed = author.copy(name = "Ada")),
        ValueSample(name = "CommitFile", value = file, copy = file.copy(), changed = file.copy(additions = 1)),
    )
}

internal fun environmentSamples(theme: Theme): List<ValueSample> {
    val style = EnvironmentVariablesStyles.Default.resolve(theme)
    val variable = EnvironmentVariable(name = "API_KEY", value = "secret")
    return listOf(
        ValueSample(
            name = "EnvironmentVariablesStyle",
            value = style,
            copy = style.copy(),
            changed = style.copy(gap = 1.dp),
        ),
        ValueSample(
            name = "EnvironmentVariable",
            value = variable,
            copy = variable.copy(),
            changed = variable.copy(value = "other"),
        ),
    )
}
