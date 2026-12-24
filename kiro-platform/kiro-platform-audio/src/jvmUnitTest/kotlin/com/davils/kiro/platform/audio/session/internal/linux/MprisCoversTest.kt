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

package com.davils.kiro.platform.audio.session.internal.linux

import com.davils.katalog.files.Disk
import com.davils.katalog.files.FilePath
import com.davils.katalog.files.exists
import com.davils.katalog.files.readBytes
import com.davils.kiro.platform.audio.tag.AudioCover
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.io.bytestring.ByteString

private fun coverOf(vararg bytes: Byte): AudioCover = AudioCover(type = "image/png", bytes = ByteString(bytes))

private fun fileOf(address: String?): FilePath = FilePath.fromUri(address.shouldNotBeNull())

private fun diskOf(dispatcher: CoroutineDispatcher = Dispatchers.IO): Disk = Disk(dispatcher)

class MprisCoversTest : FunSpec({
    test("a cover is written once, replaced by the next, and gone at the end") {
        val disk = diskOf()
        val covers = MprisCovers(disk)
        covers.addressOf(null).shouldBeNull()
        val first = covers.addressOf(coverOf(1, 2))
        covers.addressOf(coverOf(1, 2)) shouldBe first
        disk.file(fileOf(first)).readBytes() shouldBe byteArrayOf(1, 2)
        val second = covers.addressOf(coverOf(3))
        disk.file(fileOf(first)).exists() shouldBe false
        disk.file(fileOf(second)).exists() shouldBe true
        covers.close()
        disk.file(fileOf(second)).exists() shouldBe false
    }

    test("covers that were never needed leave nothing behind") {
        MprisCovers(diskOf()).close()
    }
})
