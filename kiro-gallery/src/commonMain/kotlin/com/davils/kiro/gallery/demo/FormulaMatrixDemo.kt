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

private const val ROTATION: String =
    """R(\varphi) = \begin{pmatrix} \cos\varphi & -\sin\varphi \\ \sin\varphi & \cos\varphi \end{pmatrix}"""
private const val FLOW: String =
    """f(p) = \begin{cases} 0 & \text{below } 1.2\,\text{bar} \\ k\sqrt{p} & \text{otherwise} \end{cases}"""
private const val STEPS: String =
    """\begin{aligned} P &= \frac{Q \, \Delta p}{\eta} \\ &= \frac{0.02 \cdot 4 \cdot 10^5}{0.8} \end{aligned}"""

@Composable
internal fun FormulaMatrixDemo() {
    Column(verticalArrangement = Arrangement.spacedBy(24.dp)) {
        listOf(ROTATION, FLOW, STEPS).forEach { source -> Formula(source = source, isDisplay = true) }
    }
}
