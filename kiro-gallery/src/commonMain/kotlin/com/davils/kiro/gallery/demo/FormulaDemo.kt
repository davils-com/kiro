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

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.math.formula.Formula

private val formulas: List<String> = listOf(
    """x_{1,2} = \frac{-b \pm \sqrt{b^2 - 4ac}}{2a}""",
    """\int_{-\infty}^{\infty} e^{-x^2} \, dx = \sqrt{\pi}""",
    """\sum_{n=1}^{\infty} \frac{1}{n^2} = \frac{\pi^2}{6}""",
)

@Composable
internal fun FormulaDemo() {
    Column(verticalArrangement = Arrangement.spacedBy(24.dp)) {
        formulas.forEach { source -> Formula(source = source, isDisplay = true) }
    }
}
