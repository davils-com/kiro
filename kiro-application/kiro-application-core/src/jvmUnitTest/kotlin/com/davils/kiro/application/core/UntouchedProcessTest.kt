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

package com.davils.kiro.application.core

import com.davils.kiro.application.core.fixture.studio
import com.davils.kiro.application.core.kontext.fixture.withScope
import com.davils.knot.failure.FailureOrigin
import com.davils.knot.shutdown.process.ShutdownRuntime
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class UntouchedProcessTest : FunSpec({
    context("an application without a tie to its process") {
        test("leaves the process of the JVM alone, also when a fatal failure shuts it down") {
            withScope { scope ->
                val before = ShutdownRuntime.Platform.uncaughtHandler()
                val application = studio(scope) { failure { classify { fatal<IllegalStateException>() } } }
                val _ = application.start()
                ShutdownRuntime.Platform.uncaughtHandler() shouldBe before
                application.failures.submit(IllegalStateException("broken"), FailureOrigin.Job("import"))
                val _ = application.shutdown.awaitTermination()
                ShutdownRuntime.Platform.uncaughtHandler() shouldBe before
            }
        }
    }
})
