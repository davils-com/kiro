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

package com.davils.kiro.platform.web.drive.internal.remote

import com.davils.kiro.platform.web.engine.WebOptions
import com.davils.kiro.platform.web.fixture.FakeHost
import com.davils.kiro.platform.web.fixture.FakePost
import com.davils.kiro.platform.web.resource.WebResource
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.io.bytestring.encodeToByteString

private const val HANGING: String = "kiro://app/endless.js"
private const val FILE: String = "kiro://app/a.js"
private const val OLD: String = "kiro://app/old.html"
private const val NEW: String = "https://good.example.com/new"
private const val MISSING: String = "1 missing"
private const val MOST: Int = 4_096
private const val MANY: Int = 70

private const val WAITING: Int = 3

private val options = WebOptions(
    resources = { path ->
        if (path == "endless.js") awaitCancellation()
        WebResource.of(path = path, bytes = path.encodeToByteString())
    },
)

private fun filesOf(post: RemotePost, given: WebOptions = options): RemoteFiles =
    RemoteFiles(host = FakeHost(options = given, dispatcher = UnconfinedTestDispatcher()), post = post)

private fun oneAtATime(): WebOptions {
    val lane = Semaphore(1)
    return WebOptions(resources = { path -> lane.withPermit { options.resources.find(path) } })
}

class RemoteFilesTest : FunSpec({
    test("the files of a page that was left are given up and answered once") {
        val post = FakePost()
        val files = filesOf(post)
        files.onNavigation(OLD)
        files.onWanted(id = 1, address = HANGING)
        files.onWanted(id = 2, address = FILE)
        files.onNavigation(NEW)
        post.served shouldContainExactly listOf("2 found")

        files.onMoved("$NEW#part")
        files.onMoved(NEW)

        post.served shouldContainExactly listOf("2 found", MISSING)
    }

    test("a file that waits for its turn is given up with the page as well") {
        val post = FakePost()
        val files = filesOf(post = post, given = oneAtATime())
        files.onNavigation(OLD)
        files.onWanted(id = 1, address = HANGING)
        repeat(WAITING) { number -> files.onWanted(id = number + 2, address = FILE) }
        files.onNavigation(NEW)

        files.onMoved(NEW)

        post.served shouldContainExactlyInAnyOrder listOf(MISSING, "2 missing", "3 missing", "4 missing")
    }

    test("the files of the page that is there stay") {
        val post = FakePost()
        val files = filesOf(post)
        files.onNavigation(NEW)
        files.onWanted(id = 1, address = HANGING)
        files.onMoved(NEW)
        files.onMoved("about:blank")

        post.served.shouldBeEmpty()

        files.onNavigation(NEW)
        files.onMoved(NEW)
        post.served shouldContainExactly listOf(MISSING)
    }

    test("a file that was written down is never answered again") {
        val post = FakePost(CompletableDeferred())
        val files = filesOf(post)
        files.onWanted(id = 1, address = FILE)
        files.onNavigation(NEW)

        files.onMoved(NEW)

        post.served shouldContainExactly listOf("1 found")
    }

    test("nobody answers an engine that is gone, and the next one starts anew") {
        val post = FakePost()
        val files = filesOf(post)
        files.onWanted(id = 1, address = HANGING)

        files.onGone()
        post.served.shouldBeEmpty()

        files.onWanted(id = 1, address = FILE)
        post.served shouldContainExactly listOf("1 found")
    }

    test("a file nobody may have is missing at once") {
        val post = FakePost()

        filesOf(post).refuse(1)

        post.served shouldContainExactly listOf(MISSING)
    }

    test("a page wants no files without end") {
        val files = filesOf(FakePost())
        repeat(MOST) { number -> files.onWanted(id = number, address = HANGING) }

        shouldThrow<IllegalStateException> { files.onWanted(id = MOST, address = HANGING) }
    }

    test("a page with frames without end is forgotten, its files are not") {
        val post = FakePost()
        val files = filesOf(post)
        files.onWanted(id = 1, address = HANGING)
        repeat(MANY) { number -> files.onNavigation("https://good.example.com/$number") }

        files.onMoved("https://good.example.com/0")
        post.served.shouldBeEmpty()

        files.onMoved("https://good.example.com/${MANY - 1}")
        post.served shouldContainExactly listOf(MISSING)
    }
})
