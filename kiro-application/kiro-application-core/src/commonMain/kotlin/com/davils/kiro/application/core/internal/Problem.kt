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

package com.davils.kiro.application.core.internal

import com.davils.kiro.application.core.ViolationCodes
import com.davils.kore.core.validation.Validatable
import com.davils.kore.core.validation.ValidationScope
import com.davils.kore.core.validation.validate
import com.davils.kore.core.validation.violation.Violation
import com.davils.kore.core.validation.violation.ViolationCode

internal class Problem private constructor(private val message: String, private val code: ViolationCode) : Validatable {
    val violations: List<Violation> get() = validate(subject = "application").violations

    override fun ValidationScope.validate() {
        fail(message, code)
    }

    override fun toString(): String = "Problem($code)"

    companion object {
        val REPEATED: Problem = Problem(message = "is declared more than once", code = ViolationCode.DUPLICATE)

        val RESERVED: Problem = Problem(
            message = "is set by the application and cannot be replaced",
            code = ViolationCodes.RESERVED,
        )

        val UNBOUNDED_ARGUMENTS: Problem = Problem(
            message = "are more or longer than an application takes",
            code = ViolationCodes.UNBOUNDED_ARGUMENTS,
        )

        val MISPLACED_IDENTITY: Problem = Problem(
            message = "must be declared in kiro { }, not in kaddon { }",
            code = ViolationCodes.MISPLACED_IDENTITY,
        )
    }
}
