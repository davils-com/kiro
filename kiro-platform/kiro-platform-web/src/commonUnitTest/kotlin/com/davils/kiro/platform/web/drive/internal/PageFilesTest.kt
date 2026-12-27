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

package com.davils.kiro.platform.web.drive.internal

import com.davils.kiro.platform.web.address.WebOrigin
import com.davils.kiro.platform.web.engine.WebOptions
import com.davils.kiro.platform.web.resource.WebResource
import com.davils.kiro.platform.web.resource.WebResources
import com.davils.kore.core.failure.attempted
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.io.bytestring.ByteString
import kotlinx.io.bytestring.encodeToByteString

private const val ENDLESS: String = "kiro://app/endless.html"
private const val NEXT: String = "kiro://app/next.html"
private const val PARALLEL: Int = 4
private const val TEXTS: Int = 9
private const val LARGEST: Int = 64 * 1_048_576

private val resources = WebResources { path ->
    check(path != "broken.html") { "broken" }
    if (path == "endless.html") awaitCancellation()
    val size = LARGEST.takeIf { path == "large.bin" } ?: (LARGEST + 1).takeIf { path == "huge.bin" }
    val bytes = size?.let { count -> ByteString(ByteArray(count)) } ?: "file $path".encodeToByteString()
    WebResource.of(path = path, bytes = bytes).takeUnless { path.startsWith("unknown") }
}

private suspend fun PageFiles.found(address: String): ServedFile {
    var found: ServedFile? = null
    serve(address) { file -> found = file }
    return checkNotNull(found) { "Nothing was served" }
}

class PageFilesTest : FunSpec({
    test("a file of the application is found under its address") {
        val files = PageFiles(WebOptions(resources = resources))
        val address = files.addressOf("known/ü.html").toString()

        address shouldBe "kiro://app/known/%c3%bc.html"
        val file = files.found(address)
        file.isFound shouldBe true
        file.bytes shouldBe "file known/ü.html".encodeToByteString()
        file.headers["Content-Type"] shouldBe file.mediaType
        file.headers["X-Content-Type-Options"] shouldBe "nosniff"
        file.headers["Content-Security-Policy"].orEmpty() shouldNotContain "sandbox"
    }

    test("nothing else has a file") {
        runTest {
            val files = PageFiles(WebOptions(resources = resources))
            val addresses = listOf(
                "kiro://app/unknown.html",
                "kiro://app/broken.html",
                ENDLESS,
                "kiro://app/huge.bin",
                "kiro://app/../known",
                "https://a.com/known",
                "nonsense",
            )

            addresses.forEach { address ->
                val file = files.found(address)
                file.isFound shouldBe false
                file.bytes.size shouldBe 0
                file.mediaType shouldBe "text/plain"
            }
            files.found("kiro://app/large.bin").bytes.size shouldBe LARGEST
        }
    }

    test("a text lies under an address nobody can guess, held apart from everything") {
        val files = PageFiles(WebOptions(resources = resources))
        val addresses = List(TEXTS) { number -> files.keep("<p>$number</p>") }

        addresses.toSet() shouldHaveSize TEXTS
        addresses.map { address -> address.origin }.toSet() shouldBe setOf(WebOrigin.Text)
        val last = files.found(addresses.last().toString())
        last.bytes shouldBe "<p>8</p>".encodeToByteString()
        last.mediaType shouldContain "text/html"
        last.headers["Content-Security-Policy"].orEmpty() shouldContain "sandbox"
        files.found(addresses[1].toString()).isFound shouldBe true
        files.found(addresses.first().toString()).isFound shouldBe false
        files.found("kiro://text/1").isFound shouldBe false
        files.clear()
        files.found(addresses.last().toString()).isFound shouldBe false
    }

    test("a text is found wherever in it somebody jumps") {
        val files = PageFiles(WebOptions(resources = resources))
        val address = files.keep("<p id=part>1</p>")
        listOf("$address#part", "$address?a=1", "$address?a=1#part").forEach { place ->
            files.found(place).bytes shouldBe "<p id=part>1</p>".encodeToByteString()
        }
    }

    test("a page that wants everything at once gets a few files at a time") {
        runTest {
            val files = PageFiles(WebOptions(resources = resources))
            val taken = CompletableDeferred<Unit>()
            val served = mutableListOf<Int>()
            repeat(PARALLEL + 1) { number ->
                launch {
                    files.serve("kiro://app/$number.html") {
                        served += number
                        taken.await()
                    }
                }
            }
            runCurrent()

            served shouldHaveSize PARALLEL
            taken.complete(Unit)
            runCurrent()
            served shouldHaveSize PARALLEL + 1
        }
    }

    test("the page that comes next never waits for the files of the last one") {
        runTest {
            val files = PageFiles(WebOptions(resources = resources))
            val hanging = List(PARALLEL) { launch { files.found(ENDLESS) } }
            runCurrent()
            files.expect("$NEXT#part")

            files.found(NEXT).bytes shouldBe "file next.html".encodeToByteString()

            val again = async { files.found(NEXT) }
            runCurrent()
            again.isCompleted shouldBe false
            hanging.forEach { file -> file.cancel() }
            again.await().isFound shouldBe true
        }
    }

    test("a document on its way never waits for files that hang, and takes nothing from another") {
        runTest {
            val host = PageHost(options = WebOptions(resources = resources), dispatcher = UnconfinedTestDispatcher())
            val own = listOf(ENDLESS, NEXT, "$NEXT?2#part")
            val hanging = List(PARALLEL) { launch { host.files.found(ENDLESS) } }
            runCurrent()
            own.forEach { address ->
                val request = NavigationRequest(address = address, source = WebOrigin.Application, isMainFrame = false)
                host.allows(request) shouldBe true
            }
            val frame = async { attempted { host.files.found(ENDLESS) } }
            runCurrent()

            host.files.found(NEXT).isFound shouldBe true
            host.files.found("$NEXT?2").isFound shouldBe true

            currentTime shouldBe 0
            frame.isCompleted shouldBe false
            (hanging + frame).forEach { file -> file.cancel() }
            host.close()
        }
    }

    test("a page that hangs gives way to the one after it") {
        runTest {
            val files = PageFiles(WebOptions(resources = resources))
            files.expect(ENDLESS)
            val hanging = async { attempted { files.found(ENDLESS) } }
            runCurrent()
            files.expect(NEXT)

            files.found(NEXT).isFound shouldBe true

            hanging.await().isFailure shouldBe true
        }
    }
})
