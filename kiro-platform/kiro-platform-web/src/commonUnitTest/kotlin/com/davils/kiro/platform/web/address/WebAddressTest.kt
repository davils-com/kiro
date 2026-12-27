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

package com.davils.kiro.platform.web.address

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe

private const val LONG_NAME: Int = 64
private const val LONG_PATH: Int = 9_000
private const val SHOWN: Int = 40
private const val HTTP: Int = 80
private const val PLAIN: String = "http"

class WebAddressTest : FunSpec({
    test("an address knows its origin and its path") {
        val address = WebAddress.parse("HTTPS://Docs.Example.com:8443/Start?a=1#top")

        address?.origin shouldBe WebOrigin.parse("https://docs.example.com:8443")
        address?.path shouldBe "/Start?a=1#top"
        address.shouldNotBeNull().toString() shouldBe "https://docs.example.com:8443/Start?a=1#top"
    }

    test("the usual port is left out") {
        WebAddress.parse("https://example.com:443") shouldBe WebAddress.parse("https://example.com")
        WebAddress.parse("$PLAIN://example.com:80/") shouldBe WebAddress.parse("$PLAIN://example.com/")
        WebOrigin.parse("https://example.com:80")?.port shouldBe HTTP
    }

    listOf(
        "",
        "example.com",
        "https:/example.com",
        "https://",
        "https://user@example.com",
        "https://user:pw@example.com",
        "https://exa mple.com",
        "https://example.com\\@evil.com",
        "https://example.com/\u0000",
        "https://example.com/a\\b",
        "https\\://example.com/",
        "https://example.com\\?a",
        "https://bücher.example",
        "https://example.com:0",
        "https://example.com:65536",
        "https://example.com:",
        "https://example.com:8a",
        "https://-a.com",
        "https://a-.com",
        "https://a..com",
        "https://example.com.",
        "https://[::1",
        "https://[]",
        "https://[::g]",
        "https://[:::]",
        "https://[::1::]",
        "https://[1:2:3]",
        "https://[1:2:3:4:5:6:7:8:9]",
        "https://[2001:db8:0:0:0:0:0:1]",
        "https://[2001:0db8::1]",
        "https://[1:2:3:4:5:6:7::]",
        "https://[1::1:0:0:0:0]",
        "https://[::ffff:192.168.1.10]",
        "https://256.1.1.1",
        "https://192.168.001.010",
        "https://192.168.1",
        "https://1.2.3.4.5",
        "https://0xc0a8010a",
        "https://plc.0x1f",
        "https://3232235786",
        "javascript:alert(1)",
        "file:///etc/passwd",
        "ftp://example.com",
        "https://${"a".repeat(LONG_NAME)}.com",
        "https://example.com/${"a".repeat(LONG_PATH)}",
    ).forEach { text ->
        test("'${text.take(SHOWN)}' is no address") {
            WebAddress.parse(text).shouldBeNull()
        }
    }

    test("what stands behind a question mark or a hash may hold a backslash, as a browser leaves it") {
        val texts = listOf("https://example.com/a?b=c\\d", "https://example.com/a#b\\c", "https://example.com?\\")

        texts.forEach { text ->
            val address = WebAddress.parse(text).shouldNotBeNull()
            address.origin shouldBe WebOrigin.parse("https://example.com")
            address.toString() shouldBe text
        }
    }

    test("a number is written the way a browser writes it") {
        val hosts = listOf(
            "192.168.1.10",
            "0.0.0.0",
            "10.example.com",
            "0xyz",
            "[::]",
            "[::1]",
            "[fe80::]",
            "[2001:db8::1]",
            "[2001:db8::1:0:0:1]",
            "[1:0:3:4:5:6:7:8]",
            "[::ffff:c0a8:10a]",
        )
        hosts.forEach { host ->
            val address = WebAddress.parse("https://$host/").shouldNotBeNull()
            address.origin.host shouldBe host
        }
    }

    test("only https, this device and the application are safe on the way") {
        val texts = listOf("https://a.com", "http://localhost:80", "http://127.0.0.1", "http://[::1]:81", "kiro://app")

        texts.forEach { text -> WebOrigin.parse(text)?.isSecure shouldBe true }
        WebOrigin.parse("$PLAIN://example.com")?.isSecure shouldBe false
        WebOrigin.parse("kiro://app") shouldBe WebOrigin.Application
        WebOrigin.parse("kiro://text") shouldBe WebOrigin.Text
    }
})
