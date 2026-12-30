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

package com.davils.kiro.application.addon.navigation.workspace

import com.davils.kiro.application.addon.navigation.fixture.office
import com.davils.kiro.application.addon.navigation.workspace.internal.ViewTrace
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe

private const val VIEW: String = "#1"
private const val OTHER: String = "something else"

class ViewTraceTest : FunSpec({
    coroutineTestScope = true

    context("the culprit of a failure") {
        test("is the view whose measuring or drawing threw it, also as a cause, and only once") {
            val trace = ViewTrace()
            val thrown = shouldThrow<IllegalStateException> { trace.within(VIEW) { error("broken") } }
            trace.culpritOf(IllegalArgumentException(thrown)) shouldBe VIEW
            trace.culpritOf(thrown).shouldBeNull()
        }

        test("is the view that was being composed") {
            val trace = ViewTrace()
            trace.begin(VIEW)
            trace.culpritOf(IllegalStateException(OTHER)) shouldBe VIEW
            trace.culpritOf(IllegalStateException(OTHER)).shouldBeNull()
        }

        test("is unknown for any other failure") {
            val trace = ViewTrace()
            trace.begin(VIEW)
            trace.end()
            trace.within(VIEW) { 1 } shouldBe 1
            trace.culpritOf(IllegalStateException(OTHER)).shouldBeNull()
            val _ = shouldThrow<IllegalStateException> { trace.within(VIEW) { error("broken") } }
            trace.culpritOf(IllegalStateException(OTHER)).shouldBeNull()
        }

        test("is known to the workspace as long as it holds the view") {
            office {
                val _ = server(1)
                workspace.trace.begin(VIEW)
                workspace.culpritOf(IllegalStateException(OTHER)) shouldBe VIEW
                workspace.culpritOf(IllegalStateException(OTHER)).shouldBeNull()
                val _ = workspace.close(listOf(VIEW))
                workspace.trace.begin(VIEW)
                workspace.culpritOf(IllegalStateException(OTHER)).shouldBeNull()
            }
        }
    }
})
