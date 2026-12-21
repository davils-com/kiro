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

package com.davils.kiro.ui.code.stacktrace

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val FILE: String = "Main.kt"

class StackTraceTextTest : FunSpec({
    context("location") {
        test("joins the file, the line and the column") {
            locationOf(StackFrame(function = "main", file = FILE, line = 3, column = 9)) shouldBe "Main.kt:3:9"
        }

        test("leaves out what is not known") {
            locationOf(StackFrame(function = "main", file = FILE)) shouldBe FILE
            locationOf(StackFrame(function = "main", file = FILE, column = 9)) shouldBe FILE
            locationOf(StackFrame(function = "main", line = 3)) shouldBe null
        }
    }

    context("trace text") {
        test("writes the error and one line per frame") {
            val frames = listOf(StackFrame(function = "main", file = FILE, line = 3), StackFrame(function = "run"))

            traceTextOf(type = "Boom", message = "failed", frames = frames) shouldBe
                "Boom: failed\n    at main(Main.kt:3)\n    at run"
        }

        test("writes the type alone when there is no message") {
            traceTextOf(type = "Boom", message = "", frames = emptyList()) shouldBe "Boom"
        }
    }

    context("runs") {
        test("group neighbouring frames of the application and of libraries") {
            val frames = listOf(
                StackFrame(function = "a"),
                StackFrame(function = "b", isLibrary = true),
                StackFrame(function = "c", isLibrary = true),
                StackFrame(function = "d"),
            )

            val runs = runsOf(frames)

            runs.joinToString(separator = " ") { run -> "${run.key}:${run.frames.size}:${run.isLibrary}" } shouldBe
                "0:1:false 1:2:true 3:1:false"
        }

        test("are empty without frames") {
            runsOf(emptyList()) shouldBe emptyList()
        }
    }
})
