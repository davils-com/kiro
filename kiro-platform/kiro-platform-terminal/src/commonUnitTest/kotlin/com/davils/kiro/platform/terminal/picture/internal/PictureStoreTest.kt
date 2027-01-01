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

package com.davils.kiro.platform.terminal.picture.internal

import com.davils.kiro.platform.terminal.fixture.ESC
import com.davils.kiro.platform.terminal.picture.PictureCut
import com.davils.kiro.platform.terminal.picture.PictureFormat
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

private const val SIZE: Int = 1_000

private const val LIMIT: Int = 5_000

private fun data(): PictureData =
    PictureData(format = PictureFormat.Encoded, width = 1, height = 1, bytes = ByteArray(SIZE))

private fun PictureStore.keep(id: Long, shown: Set<StoredPicture> = emptySet()): StoredPicture =
    checkNotNull(add(data = data(), id = id, number = 0) { shown }) { ESC }

class PictureStoreTest : FunSpec({
    test("a full store forgets first what nobody can see or name") {
        val store = PictureStore(LIMIT)
        val seen = store.keep(1)
        val hidden = store.keep(0)
        store.keep(id = 2, shown = setOf(seen)) shouldNotBe null
        hidden.picture.shouldBeNull()
        seen.picture.shouldNotBeNull()
        store.keep(id = 3, shown = setOf(seen)) shouldNotBe null
        store.withId(2).shouldBeNull()
        seen.picture.shouldNotBeNull()
    }

    test("a shown picture goes when nothing else is left") {
        val store = PictureStore(LIMIT)
        val seen = List(2) { index -> store.keep(index + 1L) }
        store.keep(id = 3, shown = seen.toSet()) shouldNotBe null
        seen.map { stored -> stored.picture == null } shouldBe listOf(true, false)
    }

    test("the values compare by what they say") {
        val cut = PictureCut(x = 1, y = 2, width = 3, height = 4)
        cut shouldBe PictureCut(x = 1, y = 2, width = 3, height = 4)
        cut.hashCode() shouldBe PictureCut(x = 1, y = 2, width = 3, height = 4).hashCode()
        cut shouldNotBe PictureCut(x = 1, y = 2, width = 3, height = 5)
        cut.toString() shouldBe "PictureCut(x=1, y=2, 3x4)"
        checkNotNull(PictureStore(LIMIT).keep(1).picture) { ESC }.toString() shouldBe
            "TerminalPicture(1, Encoded, 1x1)"
    }
})
