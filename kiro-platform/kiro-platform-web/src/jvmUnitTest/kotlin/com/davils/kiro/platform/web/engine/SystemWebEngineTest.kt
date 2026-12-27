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

package com.davils.kiro.platform.web.engine

import com.davils.kiro.platform.web.address.WebAddress
import com.davils.kiro.platform.web.address.WebOrigin
import com.davils.kiro.platform.web.bridge.webBridge
import com.davils.kiro.platform.web.fixture.StoredProfiles
import com.davils.kiro.platform.web.fixture.WebHost
import com.davils.kiro.platform.web.fixture.becomes
import com.davils.kiro.platform.web.fixture.isEngineTest
import com.davils.kiro.platform.web.fixture.isMac
import com.davils.kiro.platform.web.fixture.isRunner
import com.davils.kiro.platform.web.fixture.openedPage
import com.davils.kiro.platform.web.fixture.patience
import com.davils.kiro.platform.web.fixture.run
import com.davils.kiro.platform.web.fixture.shown
import com.davils.kiro.platform.web.fixture.system
import com.davils.kiro.platform.web.page.WebContent
import com.davils.kiro.platform.web.page.WebDialogKind
import com.davils.kiro.platform.web.page.WebEvent
import com.davils.kiro.platform.web.page.WebFailure
import com.davils.kiro.platform.web.page.WebFailureReason
import com.davils.kiro.platform.web.policy.WebProfile
import com.davils.kiro.platform.web.policy.webPolicy
import com.davils.kiro.platform.web.resource.WebResource
import com.davils.kore.core.outcome.failureOrNull
import com.davils.kore.core.outcome.getOrNull
import io.kotest.assertions.nondeterministic.eventually
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import kotlinx.io.bytestring.encodeToByteString
import java.util.concurrent.ConcurrentLinkedQueue
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

private val quick: Duration = 3.seconds

private const val QUESTION: String = "document.title = prompt('Name?', 'me')"

private val files: Map<String, String> = mapOf(
    "index.html" to "<!doctype html><title>Home</title><link rel=stylesheet href=style.css><p id=p>Grüße</p>" +
        "<script src=app.js></script>",
    "style.css" to "#p { color: rgb(1, 2, 3) }",
    "app.js" to "kiro.ask('double', 'ab').then(answer => kiro.tell('heard', answer)); " +
        "kiro.on('greet', text => kiro.tell('heard', text + '!'))",
)

class SystemWebEngineTest : FunSpec({
    System.setProperty("apple.awt.UIElement", "true")

    test("the runners of macOS and Windows have an engine").config(enabled = isRunner) {
        systemWebEngine().capabilities.isAvailable shouldBe true
    }

    test("a page of the application runs with its style, its script and its bridge").config(enabled = isEngineTest) {
        val heard = ConcurrentLinkedQueue<String>()
        val options = WebOptions(
            resources = { path -> files[path]?.let { WebResource.of(path, it.encodeToByteString()) } },
            bridge = webBridge {
                on("double") { message -> message.text + message.text }
                on("heard") { message -> message.text.also(heard::add) }
            },
        )
        val page = openedPage(options)

        page.shown(WebContent.Resource("index.html"))
        eventually(patience) { heard.toList() shouldContain "abab" }
        page.tell(name = "greet", text = "ü\"\n</script>")
        eventually(patience) { heard.toList() shouldContain "ü\"\n</script>!" }

        val app = WebOrigin.Application
        page.state.value.title shouldBe "Home"
        page.run("return getComputedStyle(document.getElementById('p')).color", app) shouldBe "\"rgb(1, 2, 3)\""
        page.run("return await Promise.resolve({ a: 1 })", app) shouldBe "{\"a\":1}"
        page.run("document.title = 'x'", app) shouldBe "null"
        page.evaluate("throw new Error('no')", app).failureOrNull()?.reason shouldBe WebFailureReason.ScriptFailed
        page.evaluate("return 1", WebOrigin.Text).failureOrNull()?.reason shouldBe WebFailureReason.ScriptFailed
        page.find("Grüße") shouldBe true
        page.find("nowhere") shouldBe false
        page.close()
    }

    test("a page reaches only what the policy names").config(enabled = isEngineTest) {
        WebHost(mapOf("/x.html" to "x", "/data" to "data")).use { foreign ->
            val foreignPage = "${foreign.origin}/x.html"
            val pages = mapOf(
                "/" to "<title>Allowed</title><p>content</p><a id=out href='$foreignPage'>x</a>",
                "/own" to "own",
                "/a.zip" to "zip",
            )
            val events = ConcurrentLinkedQueue<WebEvent>()
            WebHost(pages).use { host ->
                val policy = webPolicy {
                    pages { allow(host.origin) }
                    downloads { allow(host.origin) }
                }
                val page = openedPage(WebOptions(policy))
                val listening = CoroutineScope(currentCoroutineContext()).launch(start = CoroutineStart.UNDISPATCHED) {
                    page.events.collect(events::add)
                }
                val origin = WebOrigin.parse(host.origin).shouldNotBeNull()

                page.shown(host.start)
                val fetch = "try { return (await fetch(address)).status } catch (refused) { return 'refused' }"
                page.run("const address = '${host.origin}/own'; $fetch", origin) shouldBe "200"
                page.run("const address = '${foreign.origin}/data'; $fetch", origin) shouldBe "\"refused\""
                page.run("return typeof globalThis.kiro", origin) shouldBe "\"undefined\""
                page.run("document.getElementById('out').click()", origin)
                eventually(patience) {
                    events.filterIsInstance<WebEvent.Blocked>().map(WebEvent.Blocked::address) shouldContain foreignPage
                }
                page.run("location.href = 'file:///etc/passwd'", origin)
                page.run("location.href = '/a.zip'", origin)
                eventually(patience) {
                    val files = events.filterIsInstance<WebEvent.DownloadRequested>()
                    files.single().name shouldBe "a.zip"
                }
                page.state.value.address shouldBe WebAddress.parse(host.start)
                page.close()
                listening.cancel()
            }
            foreign.asked.toList() shouldNotContain "/data"
            foreign.asked.toList() shouldNotContain "/x.html"
        }
    }

    test("macOS says that it allows no plain connection to a full name").config(enabled = isMac && isEngineTest) {
        WebHost(mapOf("/" to "<title>Device</title>")).use { host ->
            val origin = host.origin.replace(oldValue = "127.0.0.1", newValue = "device.localhost")
            val page = openedPage(WebOptions(webPolicy { pages { allowInsecure(origin) } }))

            page.load(WebContent.of("$origin/").shouldNotBeNull())

            page.becomes { state -> state.failure != null }.failure?.reason shouldBe WebFailureReason.NotAllowed
            host.asked.toList() shouldNotContain "/"
            page.close()
        }
    }

    test("a stored profile keeps what a page stored and opens again at once").config(enabled = isEngineTest) {
        WebHost(mapOf("/" to "<title>Kept</title>")).use { host ->
            val origin = WebOrigin.parse(host.origin).shouldNotBeNull()

            suspend fun visit(kept: WebProfile, script: String): String? {
                val policy = webPolicy {
                    profile = kept
                    pages { allow(host.origin) }
                }
                val page = openedPage(WebOptions(policy))
                page.shown(host.start)
                return page.run(script, origin).also { page.close() }
            }

            StoredProfiles.use { own ->
                val store = "localStorage.setItem('a', '1'); document.cookie = 'b=2; max-age=1000'"
                val read = "return localStorage.getItem('a') + document.cookie"

                visit(own, store) shouldBe "null"
                visit(own, read) shouldBe "\"1b=2\""
                visit(WebProfile.Temporary, read) shouldBe "\"null\""
                visit(own, read) shouldBe "\"1b=2\""
            }
        }
    }

    test("pages share a stored profile where the engine can").config(enabled = isEngineTest) {
        StoredProfiles.use { own ->
            val options = WebOptions(webPolicy { profile = own })
            val first = openedPage(options)
            val second = systemWebEngine().open(options)

            second.failureOrNull()?.reason shouldBe WebFailureReason.Unsupported.takeIf { system == "Linux" }
            withTimeout(quick) { first.close() }
            second.getOrNull()?.close()
        }
    }

    test("a page asks and waits, goes back and forward and survives a wrong address").config(enabled = isEngineTest) {
        val page = openedPage(WebOptions())

        page.shown(WebContent.Text("<title>One</title><script>setTimeout(() => { $QUESTION })</script>"))
        val dialog = withTimeout(patience) { page.state.first { it.dialog != null } }.dialog.shouldNotBeNull()
        dialog.kind shouldBe WebDialogKind.Input
        dialog.suggestion shouldBe "me"
        dialog.accept("Ada")
        withTimeout(patience) { page.state.first { it.title == "Ada" } }
        page.shown(WebContent.Text("<title>Two</title>"))
        page.becomes { state -> state.title == "Two" && state.hasPrevious }
        page.shown(WebContent.Text("<title>Three</title>"))
        withTimeout(patience) { page.state.first { it.title == "Three" && it.hasPrevious } }
        page.back()
        withTimeout(patience) { page.state.first { it.title == "Two" && it.hasNext } }
        page.load(WebContent.of("https://example.com/").shouldNotBeNull())
        page.state.value.failure shouldBe WebFailure(WebFailureReason.NotAllowed)
        page.close()
        page.close()
    }
})
