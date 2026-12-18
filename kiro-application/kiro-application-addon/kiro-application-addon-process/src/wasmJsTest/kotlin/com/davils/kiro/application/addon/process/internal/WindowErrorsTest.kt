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

@file:OptIn(ExperimentalWasmJsInterop::class)

package com.davils.kiro.application.addon.process.internal

import com.davils.knot.failure.FailureFingerprint
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.types.shouldBeInstanceOf

@JsFun(
    "() => { const target = new EventTarget(); " +
        "globalThis.addEventListener = target.addEventListener.bind(target); " +
        "globalThis.removeEventListener = target.removeEventListener.bind(target); " +
        "globalThis.raiseForTest = (event) => target.dispatchEvent(event); }",
)
private external fun openWindow()

@JsFun(
    "() => { delete globalThis.addEventListener; delete globalThis.removeEventListener; " +
        "delete globalThis.raiseForTest; }",
)
private external fun closeWindow()

@JsFun(
    "() => { const event = new Event('error'); event.error = new TypeError('first'); " +
        "globalThis.raiseForTest(event); }",
)
private external fun raiseError()

@JsFun(
    "() => { function elsewhere() { return new TypeError('second'); } " +
        "const event = new Event('error'); event.error = elsewhere(); globalThis.raiseForTest(event); }",
)
private external fun raiseOtherError()

@JsFun("() => { globalThis.raiseForTest(new Event('error')); }")
private external fun raiseWithoutCause()

@JsFun(
    "() => { const event = new Event('unhandledrejection'); event.reason = 'refused'; " +
        "globalThis.raiseForTest(event); }",
)
private external fun rejectWithText()

private fun recorded(raise: () -> Unit): List<Pair<String, Throwable>> {
    val seen = mutableListOf<Pair<String, Throwable>>()
    openWindow()
    try {
        val listening = WindowErrors.listen { event, cause -> seen += event to cause }
        raise()
        listening.close()
        raise()
    } finally {
        closeWindow()
    }
    return seen
}

internal class WindowErrorsTest : FunSpec({
    context("the errors of the window") {
        test("arrive once with their cause until listening ends") {
            val [event, cause] = recorded(::raiseError).single()
            event shouldBe "error"
            cause.shouldBeInstanceOf<JsException>()
            cause.message shouldBe "first"
        }

        test("keep different fingerprints when they come from different places") {
            val first = recorded(::raiseError).single().second
            val second = recorded(::raiseOtherError).single().second
            FailureFingerprint.of(first) shouldNotBe FailureFingerprint.of(second)
        }

        test("arrive without a cause when the browser hides it") {
            val [_, cause] = recorded(::raiseWithoutCause).single()
            cause.shouldBeInstanceOf<IllegalStateException>()
        }

        test("arrive for a rejected promise, whatever it was rejected with") {
            val [event, cause] = recorded(::rejectWithText).single()
            event shouldBe "unhandledrejection"
            cause.shouldBeInstanceOf<JsException>()
        }

        test("are not listened to where there is no window") {
            val seen = mutableListOf<Throwable>()
            val listening = WindowErrors.listen { _, cause -> seen += cause }
            listening.close()
            seen.shouldBeEmpty()
        }
    }
})
