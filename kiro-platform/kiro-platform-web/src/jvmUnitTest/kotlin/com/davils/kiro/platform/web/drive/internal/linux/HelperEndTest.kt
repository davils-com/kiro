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

package com.davils.kiro.platform.web.drive.internal.linux

import com.davils.kiro.platform.web.page.WebFailure
import com.davils.kiro.platform.web.page.WebFailureReason
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val NOT_STARTED: Int = 127
private const val KILLED: Int = 137
private const val NO_WEBKIT: String = "kiro-web-view: error while loading shared libraries: libwebkit2gtk-4.1.so.0: " +
    "cannot open shared object file: No such file or directory"
private const val NO_SYMBOL: String = "/proc/1/fd/5: symbol lookup error: /proc/1/fd/5: undefined symbol: g_new"

class HelperEndTest : FunSpec({
    test("a program that cannot start says what is missing") {
        val missing = WebFailure(WebFailureReason.EngineMissing, "webkit2gtk-4.1 is not installed")

        HelperEnd.of(code = NOT_STARTED, said = "") shouldBe missing
        HelperEnd.of(code = NOT_STARTED, said = "$NO_WEBKIT\n") shouldBe missing
        HelperEnd.of(code = NOT_STARTED, said = "more\n$NO_SYMBOL\n") shouldBe
            WebFailure(WebFailureReason.EngineMissing, NO_SYMBOL)
    }

    test("any other end is one that can be tried again, with its number or its signal") {
        HelperEnd.of(code = 1, said = "A warning\nThere is no\u0000 screen\n") shouldBe
            WebFailure(WebFailureReason.Crashed, "the helper ended with 1, last said: There is no screen")
        HelperEnd.of(code = KILLED, said = "") shouldBe
            WebFailure(WebFailureReason.Crashed, "the helper ended with signal 9")
        HelperEnd.of(code = null, said = "") shouldBe WebFailure(WebFailureReason.Crashed, "the helper went silent")
    }
})
