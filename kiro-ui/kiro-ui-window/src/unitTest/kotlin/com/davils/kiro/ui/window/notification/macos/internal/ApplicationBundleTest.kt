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

@file:OptIn(DavilsInternal::class)

package com.davils.kiro.ui.window.notification.macos.internal

import com.davils.kiro.ui.window.notification.NotificationButton
import com.davils.kore.core.annotation.DavilsInternal
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

private const val ID: String = "com.acme.studio"

private const val PATH: String = "/Applications/Studio.app"

class ApplicationBundleTest : FunSpec({
    context("an application bundle") {
        test("is a directory of its kind with an id") {
            isApplication(path = PATH, id = ID) shouldBe true
            isApplication(path = "$PATH/", id = ID) shouldBe true
        }

        test("is neither the launcher of a JVM, which has an id of its own, nor a bundle without one") {
            isApplication(path = "/jbr/Contents/Home/bin", id = "com.jetbrains.jbr.java") shouldBe false
            isApplication(path = PATH, id = null) shouldBe false
            isApplication(path = null, id = ID) shouldBe false
        }
    }

    context("the category of a notification") {
        test("is the same for the same buttons only") {
            val open = NotificationButton(id = "a", label = "bc")
            val other = NotificationButton(id = "ab", label = "c")

            categoryIdOf(listOf(open)) shouldBe categoryIdOf(listOf(open.copy()))
            categoryIdOf(listOf(open)) shouldNotBe categoryIdOf(listOf(other))
            categoryIdOf(emptyList()) shouldBe "plain"
        }
    }
})
