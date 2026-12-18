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

package com.davils.kiro.application.addon.navigation.stack

import com.davils.kiro.application.addon.navigation.fixture.Home
import com.davils.kiro.application.addon.navigation.fixture.ServerPage
import com.davils.kiro.application.addon.navigation.guard.Denial
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

class StackValuesTest : FunSpec({
    context("options") {
        test("are compared and shown by their launch mode and pop") {
            val options = NavigationOptions(launch = Launch.Replace, popUpTo = PopUpTo(Home, isInclusive = true))
            options shouldBe NavigationOptions(launch = Launch.Replace, popUpTo = PopUpTo(Home, isInclusive = true))
            options.hashCode() shouldBe
                NavigationOptions(launch = Launch.Replace, popUpTo = PopUpTo(Home, isInclusive = true)).hashCode()
            options shouldNotBe NavigationOptions.DEFAULT
            options.equals(Launch.Replace) shouldBe false
            options.toString() shouldBe "NavigationOptions(launch=Replace, popUpTo=PopUpTo(home, isInclusive=true))"
            PopUpTo(Home) shouldNotBe PopUpTo(ServerPage)
            PopUpTo(Home) shouldNotBe PopUpTo(Home, isInclusive = true)
            PopUpTo(Home).equals(Home) shouldBe false
            NavigationOptions.DEFAULT.hashCode() shouldBe NavigationOptions().hashCode()
        }
    }

    context("results") {
        test("name themselves without values") {
            listOf(
                NavigationResult.NotFound,
                NavigationResult.Busy,
                NavigationResult.NoHistory,
                NavigationResult.Cancelled,
            ).map { result -> result.toString() } shouldBe listOf("NotFound", "Busy", "NoHistory", "Cancelled")
            NavigationResult.TimedOut(NavigationStage.Pipeline).toString() shouldBe "TimedOut(Pipeline)"
            NavigationResult.TimedOut(NavigationStage.Pipeline).hashCode() shouldBe NavigationStage.Pipeline.hashCode()
            NavigationResult.TimedOut(NavigationStage.Pipeline).equals(NavigationStage.Pipeline) shouldBe false
            NavigationResult.Denied(Denial.STACK_FULL).hashCode() shouldBe
                Denial.STACK_FULL.hashCode()
            NavigationResult.Denied(Denial.STACK_FULL).equals(Home) shouldBe false
            PageResult.Dismissed.toString() shouldBe "Dismissed"
            PageResult.Delivered(1).equals(1) shouldBe false
            val key = resultKey<String>(name = "picked")
            key.toString() shouldBe "ResultKey(picked)"
            key shouldNotBe resultKey<String>(name = key.name)
        }
    }
})
