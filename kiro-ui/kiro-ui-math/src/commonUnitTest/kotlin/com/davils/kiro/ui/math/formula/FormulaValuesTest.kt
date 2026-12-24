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

package com.davils.kiro.ui.math.formula

import androidx.compose.ui.graphics.Color
import com.davils.kiro.ui.core.Theme
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.string.shouldStartWith

class FormulaValuesTest : FunSpec({
    test("a style equals its copy, differs from a changed one and describes itself") {
        val style = FormulaStyles.Default.resolve(Theme.light())

        style.copy() shouldBe style
        style.copy().hashCode() shouldBe style.hashCode()
        style.copy(color = Color.Red) shouldNotBe style
        style.toString() shouldStartWith "FormulaStyle"
    }

    test("a failure equals one of the same reason and position") {
        val failure = FormulaFailure(reason = FormulaFailureReason.TooLong, position = 1)

        failure shouldBe FormulaFailure(reason = FormulaFailureReason.TooLong, position = 1)
        failure.hashCode() shouldBe FormulaFailure(reason = FormulaFailureReason.TooLong, position = 1).hashCode()
        failure shouldNotBe FormulaFailure(reason = FormulaFailureReason.TooLong, position = 2)
        failure.toString() shouldBe "FormulaFailure(reason=TooLong, position=1)"
    }
})
