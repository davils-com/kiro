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

@file:OptIn(ExperimentalCoroutinesApi::class)

package com.davils.kiro.application.addon.filesystem

import com.davils.kiro.application.addon.filesystem.fixture.Inspected
import com.davils.kiro.application.addon.filesystem.fixture.Watched
import com.davils.kiro.application.addon.filesystem.internal.NoSharedStorage
import com.davils.kiro.application.addon.filesystem.internal.PolicyState
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

private val ROUND: Duration = 30.seconds

private const val LOOKS: Int = 3

private const val CHANGEABLE: String = "The user of the application can change the directory of the policy"

private const val UNCHECKED: String = "The policy of an administrator could not be checked"

private const val TRUSTED: String = "The policy of an administrator can be trusted again"

private fun TestScope.pass(rounds: Int) {
    advanceTimeBy(ROUND * rounds)
    runCurrent()
}

class PolicyWatchTest : FunSpec({
    test("looks at the shared directory every 30 seconds for as long as the file system is open") {
        runTest {
            val shared = Inspected(listOf { PolicyState.Sound })
            val watched = Watched(shared)
            val job = launch { watched.watch.run() }
            pass(LOOKS)
            shared.count shouldBe LOOKS
            watched.messages shouldBe emptyList()
            job.cancelAndJoin()
        }
    }

    test("ends at once where nothing is shared") {
        runTest {
            Watched(NoSharedStorage).watch.run()
            testScheduler.currentTime shouldBe 0L
        }
    }

    test("goes on after a round that failed and tells once that it did and that it is over") {
        runTest {
            val shared = Inspected(
                listOf(
                    { error("The directory cannot be read") },
                    { PolicyState.Unchecked },
                    { PolicyState.Sound },
                ),
            )
            val watched = Watched(shared)
            val job = launch { watched.watch.run() }
            pass(rounds = 2)
            watched.watch.isTrusted shouldBe false
            watched.messages shouldBe listOf(UNCHECKED)
            pass(rounds = 1)
            watched.watch.isTrusted shouldBe true
            watched.messages shouldBe listOf(UNCHECKED, TRUSTED)
            job.cancelAndJoin()
        }
    }

    test("warns once of a policy the user can change, which is trusted only where it is tolerated") {
        runTest {
            listOf(ChangeablePolicy.Refuse to false, ChangeablePolicy.Warn to true).forEach { [tolerance, isTrusted] ->
                val watched = Watched(Inspected(listOf { PolicyState.Changeable }), tolerance)
                watched.watch.inspect()
                watched.watch.inspect()
                watched.watch.isTrusted shouldBe isTrusted
                watched.messages shouldBe listOf(CHANGEABLE)
                if (!isTrusted) shouldThrow<IllegalStateException> { watched.watch.verify() }
            }
        }
    }

    test("never trusts a policy that could not be checked, not even where a changeable one is tolerated") {
        runTest {
            val watched = Watched(Inspected(listOf { PolicyState.Unchecked }), ChangeablePolicy.Warn)
            watched.watch.inspect()
            watched.watch.isTrusted shouldBe false
            shouldThrow<IllegalStateException> { watched.watch.verify() }
        }
    }
})
