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

package com.davils.kiro.gallery.demo

import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.markdown.parser.MarkdownParser
import com.davils.kiro.ui.markdown.view.Markdown
import com.davils.kiro.ui.markdown.view.rememberMarkdownState
import com.davils.kiro.ui.math.markdown.markdownFormulas

private val report: String = listOf(
    "## Power of the pump",
    "",
    $$"""The power follows from the flow $Q$, the pressure $\Delta p$ and the efficiency $\eta$:""",
    "",
    "$$",
    """P = \frac{Q \, \Delta p}{\eta}""",
    "$$",
    "",
    """With $\eta = 0.8$ the pump needs **10 kW**.""",
    "",
    """A formula that cannot be read, such as $\unknown{x}$, shows its source.""",
).joinToString(separator = "\n")

@Composable
internal fun FormulaMarkdownDemo() {
    val parser = remember { MarkdownParser(extensions = listOf(markdownFormulas())) }
    Markdown(state = rememberMarkdownState(text = report, parser = parser), modifier = Modifier.width(560.dp))
}
