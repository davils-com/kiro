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

package com.davils.kiro.application.addon.navigation.ui

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

class StartLookTest : FunSpec({
    context("a settled look") {
        test("waits half a second unless it is told otherwise, and equals one that waits as long") {
            val look = StartLook.Settled()
            look.patience shouldBe 500.milliseconds
            look shouldBe StartLook.Settled(patience = 500.milliseconds)
            look.hashCode() shouldBe StartLook.Settled(patience = 500.milliseconds).hashCode()
            look shouldNotBe StartLook.Settled(patience = 1.seconds)
            look shouldNotBe StartLook.Live
            "$look" shouldBe "Settled(patience=500ms)"
        }

        test("refuses a patience that is negative or endless") {
            listOf((-1).seconds, Duration.INFINITE).forEach { patience ->
                shouldThrow<IllegalArgumentException> { StartLook.Settled(patience = patience) }
            }
        }
    }
})
