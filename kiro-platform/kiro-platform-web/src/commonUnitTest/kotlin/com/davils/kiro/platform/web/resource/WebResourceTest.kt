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

package com.davils.kiro.platform.web.resource

import com.davils.kiro.platform.web.resource.internal.ResourcePath
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import kotlinx.io.bytestring.ByteString

private const val LONG_PATH: Int = 3_000
private const val SHOWN: Int = 20

class WebResourceTest : FunSpec({
    test("the ending of a name tells the type") {
        WebResource.of(path = "a/style.CSS", bytes = ByteString()).mediaType shouldBe "text/css;charset=utf-8"
        WebResource.of(path = "a.b/none", bytes = ByteString()).mediaType shouldBe "application/octet-stream"
        shouldThrow<IllegalArgumentException> { WebResource(bytes = ByteString(), mediaType = "text/html\r\nX: 1") }
        shouldThrow<IllegalArgumentException> { WebResource(bytes = ByteString(), mediaType = "") }
    }

    test("a path is read without its query") {
        ResourcePath.of("/a/b%20c.html?x=1#top") shouldBe "a/b c.html"
        ResourcePath.of("/caf%C3%A9.html") shouldBe "café.html"
        ResourcePath.of("/${ResourcePath.written("bücher/ä b%.html")}") shouldBe "bücher/ä b%.html"
    }

    listOf(
        "/",
        "/../x",
        "/a/../x",
        "/a/%2e%2e/x",
        "/a//b",
        "/a/./b",
        "/%2E%2E%2Fx",
        "/a%5C..%5Cb",
        "/a%00",
        "/%",
        "/%4",
        "/%zz",
        "/%+1",
        "/%FF",
        "/C:/x",
        "/ü",
        "/${"a".repeat(LONG_PATH)}",
    ).forEach { path ->
        test("'${path.take(SHOWN)}' leads nowhere") {
            ResourcePath.of(path).shouldBeNull()
        }
    }
})
