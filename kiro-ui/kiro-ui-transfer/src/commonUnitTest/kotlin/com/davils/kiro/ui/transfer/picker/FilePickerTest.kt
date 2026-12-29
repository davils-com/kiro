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

package com.davils.kiro.ui.transfer.picker

import com.davils.kiro.ui.transfer.Limits
import com.davils.kiro.ui.transfer.content.MemoryTransferFile
import com.davils.kiro.ui.transfer.testing.FilePickerMock
import com.davils.kore.core.outcome.Outcome
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

private const val ARCHIVE: String = "tar.gz"

private const val TITLE: String = "Project"
private const val HOME: String = "/home/ada"

class FilePickerTest : FunSpec({
    test("a request takes extensions in every form and refuses what is none") {
        val request = FileRequest(extensions = setOf(".PDF", ARCHIVE))

        request.extensions shouldBe setOf("pdf", ARCHIVE)
        request shouldBe FileRequest(extensions = setOf("pdf", "TAR.GZ"))
        request.hashCode() shouldBe FileRequest(extensions = setOf("pdf", ARCHIVE)).hashCode()
        request shouldNotBe FileRequest(isMultiple = true)
        "$request" shouldBe "FileRequest(isMultiple=false, extensions=[pdf, tar.gz])"
        listOf("", ".", "..png", "*", "a;b", "a/b").forEach { wrong ->
            shouldThrow<IllegalArgumentException> { FileRequest(extensions = setOf(wrong)) }
        }
    }

    test("the mock picks its files, remembers the requests and answers with its failure") {
        val file = MemoryTransferFile("plan.pdf")
        val picker = FilePickerMock(files = listOf(file))
        val request = FileRequest(title = "Plan")

        picker.pick(request) shouldBe Outcome.Success(listOf(file))
        picker.requests shouldBe listOf(request)
        picker.failure = FilePickerFailure.Busy
        picker.pick() shouldBe Outcome.Failure(FilePickerFailure.Busy)
    }

    test("a request for a directory compares by its values, hides them and refuses a null character") {
        val request = DirectoryRequest(title = TITLE, start = HOME)

        request shouldBe DirectoryRequest(title = TITLE, start = HOME)
        request.hashCode() shouldBe DirectoryRequest(title = TITLE, start = HOME).hashCode()
        request shouldNotBe DirectoryRequest(title = TITLE)
        "$request" shouldBe "DirectoryRequest(hasTitle=true, hasStart=true)"
        shouldThrow<IllegalArgumentException> { DirectoryRequest(start = "/home\u0000/ada") }
    }

    test("the mock picks its directory, remembers the requests and answers with its failure") {
        val picker = FilePickerMock(directory = MemoryTransferFile("dev"))
        val request = DirectoryRequest(title = TITLE)

        picker.pickDirectory(request) shouldBe Outcome.Success(picker.directory)
        picker.directoryRequests shouldBe listOf(request)
        picker.directory = null
        picker.pickDirectory() shouldBe Outcome.Success(null)
        picker.failure = FilePickerFailure.Unavailable
        picker.pickDirectory() shouldBe Outcome.Failure(FilePickerFailure.Unavailable)
    }

    test("more files than the limit are refused") {
        val picked = List(Limits.MAX_FILES + 1) { index -> index }

        pickedFiles(picked) { index -> MemoryTransferFile("$index") } shouldBe
            Outcome.Failure(FilePickerFailure.TooLarge)
    }
})
