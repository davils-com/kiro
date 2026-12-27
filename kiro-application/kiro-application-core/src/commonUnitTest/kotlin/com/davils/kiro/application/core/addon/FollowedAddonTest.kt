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

package com.davils.kiro.application.core.addon

import com.davils.kaddon.core.addon.Addon
import com.davils.kaddon.core.addon.AddonContext
import com.davils.kaddon.core.addon.AddonId
import com.davils.kaddon.core.addon.Unconfigured
import com.davils.kaddon.core.addon.UnconfiguredBuilder
import com.davils.kaddon.core.addon.createAddon
import com.davils.kiro.application.core.fixture.Steps
import com.davils.kiro.application.core.fixture.virtualStudio
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.outcome.failureOrNull
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.runTest

private const val FOLLOWER: String = "follower"

private const val FIRST: String = "first"

private const val SECOND: String = "second"

private val Lead: AddonId = AddonId("com.acme.lead")

private fun lead(value: String): Addon<UnconfiguredBuilder, Unconfigured, String> =
    createAddon(id = Lead.value) { start { value } }

private fun AddonContext.followed(name: String = FOLLOWER): FollowedAddon<String> =
    FollowedAddon(context = this, addon = Lead, name = name) { addons.find(Lead, String::class) }

class FollowedAddonTest : FunSpec({
    test("renews the instance with every start and stop of the addon") {
        runTest {
            val heard = MutableStateFlow<List<String?>>(emptyList())
            val following = MutableStateFlow<FollowedAddon<String>?>(null)
            val application = virtualStudio {
                kaddon {
                    install(
                        Steps().addon(FOLLOWER, starting = {
                            val followed = followed()
                            following.value = followed
                            "$followed" shouldBe "FollowedAddon($Lead, isFound=false)"
                            followed.follow(scope) { found -> heard.update { all -> all + found } } shouldBe true
                        }),
                    )
                }
            }
            application.start().failureOrNull() shouldBe null
            application.host.load(lead(FIRST)).failureOrNull() shouldBe null
            testScheduler.runCurrent()
            following.value?.run { values.value } shouldBe FIRST
            following.value.shouldNotBeNull().toString() shouldBe "FollowedAddon($Lead, isFound=true)"

            application.host.unload(Lead).failureOrNull() shouldBe null
            testScheduler.runCurrent()
            following.value?.run { values.value } shouldBe null

            application.host.load(lead(SECOND)).failureOrNull() shouldBe null
            testScheduler.runCurrent()
            following.value?.run { values.value } shouldBe SECOND
            heard.value.filterNotNull().distinct() shouldContainExactly listOf(FIRST, SECOND)
            application.stop().isClean shouldBe true
        }
    }

    test("two followers of one name both hear the addon") {
        runTest {
            val following = MutableStateFlow<List<FollowedAddon<String>>>(emptyList())
            val application = virtualStudio {
                kaddon {
                    install(
                        Steps().addon(FOLLOWER, starting = {
                            val both = listOf(followed(), followed())
                            both.map { followed -> followed.follow(scope) } shouldContainExactly listOf(true, true)
                            following.value = both
                        }),
                    )
                }
            }
            application.start().failureOrNull() shouldBe null
            application.host.load(lead(FIRST)).failureOrNull() shouldBe null
            testScheduler.runCurrent()
            following.value.map { followed -> followed.values.value } shouldContainExactly listOf(FIRST, FIRST)
            application.stop().isClean shouldBe true
        }
    }
})
