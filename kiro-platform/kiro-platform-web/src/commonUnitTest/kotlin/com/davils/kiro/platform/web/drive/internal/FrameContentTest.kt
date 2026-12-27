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

package com.davils.kiro.platform.web.drive.internal

import com.davils.kiro.platform.web.resource.WebResource
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import io.kotest.matchers.string.shouldStartWith
import kotlinx.io.bytestring.encodeToByteString

private const val SECURITY: String = "default-src 'none'"
private const val BRIDGE: String = "<script>bridge</script>"
private const val SCRIPT: String = "<script>run(1 && 2)</script>"
private const val START: String = """<meta http-equiv="Content-Security-Policy" content="default-src 'none'">"""

private fun contentOf(mediaType: String, bridge: String = BRIDGE): FrameContent? {
    val resource = WebResource(bytes = SCRIPT.encodeToByteString(), mediaType = mediaType)
    val file = ServedFile(resource = resource, security = SECURITY)
    return FrameContent.of(file = file, security = SECURITY, bridge = bridge)
}

class FrameContentTest : FunSpec({
    test("a page runs with its policy and its bridge") {
        listOf("text/html", "text/html;charset=utf-8", "Text/HTML; charset=\"UTF-8\"").forEach { type ->
            val content = contentOf(type).shouldNotBeNull()
            content.text shouldBe "$START$BRIDGE$SCRIPT"
            content.hasBridge shouldBe true
        }
        contentOf(mediaType = "text/html", bridge = "")?.hasBridge shouldBe false
    }

    listOf("text/plain;charset=utf-8", "text/csv", "application/json", "application/xml").forEach { type ->
        test("a file of the type $type shows as the text it is, without a bridge") {
            val content = contentOf(type).shouldNotBeNull()
            content.text shouldStartWith START
            content.text shouldContain "&lt;script&gt;run(1 &amp;&amp; 2)&lt;/script&gt;"
            content.text shouldNotContain "<script"
            content.hasBridge shouldBe false
        }
    }

    listOf("image/svg+xml", "image/png").forEach { type ->
        test("a file of the type $type shows as a picture, without a bridge") {
            val content = contentOf(type).shouldNotBeNull()
            content.text shouldContain """<img alt="" src="data:$type;base64,"""
            content.text shouldNotContain "<script"
            content.hasBridge shouldBe false
        }
    }

    listOf("application/pdf", "application/octet-stream", "video/mp4", "text/html;charset=utf-16").forEach { type ->
        test("a frame cannot show the type $type") {
            contentOf(type).shouldBeNull()
        }
    }
})
