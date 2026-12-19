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

package com.davils.kiro.ui.window.notification.windows.internal

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

private const val LONG: Int = 1_000

private const val TAG: Int = 32

class GuidTest : FunSpec({
    context("an interface id") {
        test("is laid out as Windows reads it") {
            val bytes = Guid.bytesOf(ToastInterfaces.managerStatics)

            bytes.toHexString() shouldBe "3f10ac5035d29845bbef98fe4d1a3ad4"
            Guid.of(bytes) shouldBe ToastInterfaces.managerStatics
            Guid.of(Guid.bytesOf(ToastInterfaces.activatedArguments)) shouldBe ToastInterfaces.activatedArguments
        }
    }

    context("the tag of a toast") {
        test("is short and differs for every id") {
            toastTagOf("a".repeat(LONG)).length shouldBe TAG
            toastTagOf("a") shouldBe toastTagOf("a")
            toastTagOf("a") shouldNotBe toastTagOf("b")
        }
    }
})
