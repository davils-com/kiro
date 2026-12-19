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

package com.davils.kiro.ui.transfer.awt.internal

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import java.io.InputStream
import java.net.URI

private const val LINK: String = "https://davils.com/a"

private const val MAIL: String = "unknown:a"

class LinkOffersTest : FunSpec({
    context("the links that are handed to other programs") {
        test("are a list, and the first one a link of its own, on Windows and Linux") {
            val offers = LinkOffers.of(links = listOf(LINK, MAIL), osName = "Linux").toMap()

            offers.keys shouldBe setOf(Flavors.links, LinkOffers.javaLink)
            offers.getValue(Flavors.links)() shouldBe "$LINK\r\n$MAIL\r\n"
            offers.getValue(LinkOffers.javaLink)() shouldBe URI(LINK).toURL()
            LinkOffers.of(links = listOf(MAIL), osName = "Windows 11").toMap().keys shouldBe setOf(Flavors.links)
        }

        test("are the one link macOS knows, and never a file") {
            val offers = LinkOffers.of(links = listOf(LINK, MAIL), osName = "Mac OS X").toMap()

            offers.keys shouldBe setOf(LinkOffers.appleLink)
            val stream = offers.getValue(LinkOffers.appleLink)() as InputStream
            stream.use { input -> input.readBytes().decodeToString() } shouldBe LINK
        }

        test("are none without a link") {
            LinkOffers.of(links = emptyList()) shouldBe emptyList()
        }
    }
})
