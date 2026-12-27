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

import com.davils.kiro.platform.web.address.WebOrigin
import com.davils.kiro.platform.web.bridge.webBridge
import com.davils.kiro.platform.web.fixture.OwnFiles
import com.davils.kiro.platform.web.fixture.QuietHost
import com.davils.kiro.platform.web.fixture.WebHost
import com.davils.kiro.platform.web.fixture.becomes
import com.davils.kiro.platform.web.fixture.isEngineTest
import com.davils.kiro.platform.web.fixture.openedPage
import com.davils.kiro.platform.web.fixture.patience
import com.davils.kiro.platform.web.fixture.run
import com.davils.kiro.platform.web.fixture.shown
import com.davils.kiro.platform.web.fixture.system
import com.davils.kiro.platform.web.page.WebContent
import com.davils.kiro.platform.web.page.WebEvent
import com.davils.kiro.platform.web.page.WebFailureReason
import com.davils.kiro.platform.web.page.WebPage
import com.davils.kiro.platform.web.policy.WebPolicy
import com.davils.kiro.platform.web.policy.webPolicy
import io.kotest.assertions.nondeterministic.eventually
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.ints.shouldBeGreaterThan
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import java.util.concurrent.ConcurrentLinkedQueue
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

private const val ROOT: String = "/"
private const val START: String = "index.html"
private const val WAY: String = "/way"
private const val REFUSED: String = "\"refused\""
private const val VALVE: String = "valve"
private const val HANGING: Int = 8
private const val PARALLEL: Int = 4
private const val HOME: String = "<!doctype html><title>Home</title>"

private const val FORGERY: String = """<title>Forgery</title><script>
  const line = document.createElement('i');
  const join = () => document.dispatchEvent(new MouseEvent('kiro:join', { relatedTarget: line }));
  document.addEventListener('kiro:wait', join);
  join();
  const forge = () => ['1\nvalve\nforged', 'kiro://app\n1\nvalve\nforged'].forEach(text => {
    globalThis.webkit?.messageHandlers?.kiro?.postMessage(text);
    globalThis.chrome?.webview?.postMessage(text);
    globalThis.chrome?.webview?.postMessage(JSON.stringify(text));
    line.dispatchEvent(new CustomEvent('kiro:call', { detail: text }));
    document.dispatchEvent(new CustomEvent('kiro:call', { detail: text }));
    parent.postMessage({ kiro: text }, '*');
  });
  forge();
  setInterval(forge, 50);
</script>"""

private const val NAMING: String = """<!doctype html><title>Naming</title>
<link rel=preconnect href="%host%"><link rel=preconnect crossorigin href="%host%"><link rel=dns-prefetch href="%host%">
<link rel=prefetch href="%host%/a"><link rel=prerender href="%host%/b"><link rel=preload as=script href="%host%/c">
<link rel=modulepreload href="%host%/d"><link rel=manifest href="%host%/e"><link rel=stylesheet href="%host%/f">
<script type=speculationrules>{ "prefetch": [{ "urls": ["%host%/g"], "eagerness": "immediate" }],
  "prerender": [{ "urls": ["%host%/h"], "eagerness": "immediate" }] }</script>
<style>@import '%host%/i'; @font-face { font-family: a; src: url(%host%/j) }
  p { font-family: a; background: url(%host%/k) }</style>
<p>Text</p><img src="%host%/l"><img srcset="%host%/m 1x"><svg><image href="%host%/n"/></svg>
<object data="%host%/o"></object><embed src="%host%/p"><video autoplay poster="%host%/q" src="%host%/r"></video>
<audio autoplay src="%host%/s"></audio><iframe src="%host%/t"></iframe><a id=link href="#" ping="%host%/u">x</a>
<script>
  const work = (text, options) => new Worker(URL.createObjectURL(new Blob([text])), options);
  const tries = [
    () => link.click(),
    () => navigator.sendBeacon('%host%/v', 'x'),
    () => new EventSource('%host%/w'),
    () => fetch('%host%/x', { mode: 'no-cors', keepalive: true }).catch(() => 0),
    () => import('%host%/y').catch(() => 0),
    () => new WebSocket('%host%/z'.replace('http', 'ws')),
    () => work("new WebSocket('%host%/1'.replace('http', 'ws'))"),
    () => work("importScripts('%host%/2')"),
    () => work("import '%host%/3'", { type: 'module' }),
    () => new AudioContext().audioWorklet.addModule('%host%/4').catch(() => 0),
    () => document.head.append(Object.assign(document.createElement('link'), { rel: 'preconnect', href: '%host%' })),
  ];
  for (const attempt of tries) try { attempt(); } catch {}
</script>"""

private const val LEADING: String = """<link rel=prefetch href="%way%"><link rel=preload as=image href="%way%">
<img src="%way%"><iframe src="%way%"></iframe><iframe srcdoc="<img src='%way%'>"></iframe>
<script>
  fetch('%way%').catch(() => 0);
  fetch('%way%', { mode: 'no-cors' }).catch(() => 0);
  navigator.sendBeacon('%way%', 'x');
</script>"""

private const val LEADING_WITHOUT_SCRIPT: String = """<iframe sandbox srcdoc="<img src='%way%'>"></iframe>
<iframe sandbox="allow-same-origin" srcdoc="<img src='%way%'>"></iframe>
<script>
  new Worker(URL.createObjectURL(new Blob(["fetch('%way%', { mode: 'no-cors' }).catch(() => 0)"])));
</script>"""

private const val SHUT_OFF: String = """<title>Shut off</title><script>
  Object.defineProperty(globalThis, '__kiroReceive', { value: () => { document.title = 'Heard'; } });
  const forge = () => ['1\nvalve\nforged', 'kiro://app\n1\nvalve\nforged'].forEach(text => {
    globalThis.webkit?.messageHandlers?.kiro?.postMessage(text);
    globalThis.chrome?.webview?.postMessage(text);
    globalThis.chrome?.webview?.postMessage(JSON.stringify(text));
  });
  forge();
  setInterval(forge, 50);
</script>"""

private const val CLICKING: String = """<!doctype html><title>Clicking</title>
<a href="%host%/a">a</a><a href="%host%/b" target=_blank>b</a><a href="%host%/c" download>c</a>
<map name=m><area shape=default href="%host%/d"></map><img usemap="#m">
<script>
  for (const link of document.querySelectorAll('[href]')) link.click();
  Object.assign(document.createElement('a'), { href: '%host%/e' }).click();
</script>"""

private val soon: Duration = 5.seconds

private fun allowing(vararg hosts: WebHost): WebPolicy = webPolicy {
    pages { hosts.forEach { host -> allowInsecure(host.origin) } }
}

private fun attempt(action: String): String = "try { $action } catch (refused) { return 'refused' }"

private suspend fun WebPage.waits(origin: WebOrigin) {
    run("await new Promise(done => setTimeout(done, 1000)); return 1", origin) shouldBe "1"
}

private fun originOf(host: WebHost): WebOrigin = WebOrigin.parse(host.origin).shouldNotBeNull()

class HostilePageTest : FunSpec({
    System.setProperty("apple.awt.UIElement", "true")

    test("nobody but a page of the application speaks for the application").config(enabled = isEngineTest) {
        val heard = ConcurrentLinkedQueue<String>()
        val bridge = webBridge { on(VALVE) { message -> message.text.also { heard += "${message.origin} $it" } } }
        WebHost(mapOf(ROOT to FORGERY)).use { foreign ->
            val own = "$HOME<iframe src='${foreign.origin}/'></iframe><script>kiro.tell('valve', 'own')</script>"
            val files = OwnFiles(mapOf(START to own))
            val page = openedPage(WebOptions(policy = allowing(foreign), resources = files, bridge = bridge))

            page.shown(foreign.origin + ROOT)
            page.shown(WebContent.Text(FORGERY))
            page.shown(WebContent.Resource(START))
            eventually(patience) { foreign.asked.count { path -> path == ROOT } shouldBe 2 }
            page.waits(WebOrigin.Application)

            heard.toList() shouldContainExactly listOf("kiro://app own")
            page.close()
        }
    }

    test("a page that its server shuts off speaks and hears for nobody").config(enabled = isEngineTest) {
        val heard = ConcurrentLinkedQueue<String>()
        val bridge = webBridge { on(VALVE) { message -> message.text.also(heard::add) } }
        val headers = mapOf("Content-Security-Policy" to "sandbox allow-scripts")
        WebHost(pages = mapOf(ROOT to SHUT_OFF), headers = headers).use { foreign ->
            val policy = webPolicy {
                pages { allowInsecure(foreign.origin) }
                bridge { allowInsecure(foreign.origin) }
            }
            val page = openedPage(WebOptions(policy = policy, bridge = bridge))

            page.shown(foreign.origin + ROOT)
            page.becomes { state -> state.title == "Shut off" }
            page.tell(name = "valve", text = "secret")
            page.run("return 1", originOf(foreign)).shouldBeNull()
            page.shown(WebContent.Text(HOME))
            page.waits(WebOrigin.Text)

            page.state.value.title shouldBe "Home"
            heard.shouldBeEmpty()
            page.close()
        }
    }

    test("a text has no storage, no name and no file of the application").config(enabled = isEngineTest) {
        val files = OwnFiles(mapOf(START to HOME, "a.js" to "document.title = 'loaded'"))
        val page = openedPage(WebOptions(resources = files))
        val html = "<title>Text</title><script src='kiro://app/a.js'></script><iframe src='kiro://app/$START'></iframe>"

        page.shown(WebContent.Text(html))

        page.state.value.title shouldBe "Text"
        page.run(attempt("return localStorage.length"), WebOrigin.Text) shouldBe REFUSED
        page.run(attempt("return (await fetch('kiro://app/$START')).status"), WebOrigin.Text) shouldBe REFUSED
        page.run("location.href = 'kiro://app/$START'", WebOrigin.Text)
        page.run("setTimeout(() => alert('?'), 300)", WebOrigin.Text)
        val dialog = page.becomes { state -> state.dialog != null }.dialog.shouldNotBeNull()
        dialog.origin.shouldBeNull()
        dialog.dismiss()
        files.asked.shouldBeEmpty()
        page.close()
    }

    test("no foreign page gets a file of the application, whoever sends it there").config(enabled = isEngineTest) {
        val files = OwnFiles(mapOf(START to HOME, "a.js" to "document.title = 'loaded'"))
        val target = "kiro://app/$START"
        val foreignPages = mapOf(
            ROOT to "<title>Foreign</title><script src='kiro://app/a.js'></script><iframe src='$target'></iframe>",
            "/redirect" to "${WebHost.TO}$target",
        )
        WebHost(foreignPages).use { foreign ->
            val page = openedPage(WebOptions(policy = allowing(foreign), resources = files))
            val events = ConcurrentLinkedQueue<WebEvent>()
            val listening = CoroutineScope(currentCoroutineContext()).launch(start = CoroutineStart.UNDISPATCHED) {
                page.events.collect(events::add)
            }

            page.shown(foreign.origin + ROOT)
            page.state.value.title shouldBe "Foreign"
            page.run(attempt("return (await fetch('$target')).status"), originOf(foreign)) shouldBe REFUSED
            page.run("location.href = '$target'", originOf(foreign))
            page.load(WebContent.of("${foreign.origin}/redirect").shouldNotBeNull())
            eventually(patience) { foreign.asked.toList() shouldContain "/redirect" }
            page.waits(originOf(foreign))

            val shown = page.state.value
            shown.address?.origin shouldBe originOf(foreign)
            files.asked.shouldBeEmpty()
            events.filterIsInstance<WebEvent.Blocked>().map(WebEvent.Blocked::address) shouldContain target
            listening.cancel()
            page.close()
        }
    }

    test("nothing leads past the policy sideways").config(enabled = isEngineTest) {
        WebHost(mapOf(ROOT to HOME)).use { hidden ->
            val place = hidden.origin.substringAfter("://")
            val files = OwnFiles(mapOf(START to HOME))
            val page = openedPage(WebOptions(resources = files))
            page.shown(WebContent.Resource(START))
            val socket = "return await new Promise(done => { const socket = new WebSocket('ws://$place/'); " +
                "socket.onopen = () => done('open'); socket.onerror = () => done('refused'); })"
            val ways = listOf(
                "return globalThis.RTCPeerConnection ? 'there' : 'refused'",
                "return globalThis.webkitRTCPeerConnection ? 'there' : 'refused'",
                "return globalThis.WebTransport ? 'there' : 'refused'",
                "return (await fetch('${hidden.origin}/')).status",
                "return navigator.sendBeacon('${hidden.origin}/beacon') ? 'refused' : 'refused'",
                "new Image().src = '${hidden.origin}/image'; return 'refused'",
                "document.head.innerHTML += '<link rel=preconnect href=${hidden.origin}>'; return 'refused'",
                socket,
            )

            ways.map { way -> page.run(attempt(way), WebOrigin.Application) }.distinct() shouldBe listOf(REFUSED)
            page.waits(WebOrigin.Application)
            hidden.asked.shouldBeEmpty()
            page.close()
        }
    }

    test("nothing a page names is fetched, prepared or loaded ahead").config(enabled = isEngineTest) {
        QuietHost().use { hidden ->
            val html = NAMING.replace(oldValue = "%host%", newValue = hidden.origin)
            WebHost(mapOf(ROOT to html)).use { foreign ->
                val files = OwnFiles(mapOf(START to html))
                val page = openedPage(WebOptions(policy = allowing(foreign), resources = files))
                val address = WebContent.of(foreign.origin + ROOT).shouldNotBeNull()
                val contents = mapOf(
                    WebOrigin.Application to WebContent.Resource(START),
                    WebOrigin.Text to WebContent.Text(html),
                    originOf(foreign) to address,
                )

                contents.forEach { [origin, content] ->
                    page.shown(content)
                    page.state.value.title shouldBe "Naming"
                    page.waits(origin)
                }
                page.close()
            }
            hidden.visits.get() shouldBe 0

            val open = openedPage(WebOptions(webPolicy { resources { allowInsecure(hidden.origin) } }))
            open.shown(WebContent.Text(html))
            eventually(patience) { hidden.visits.get() shouldBeGreaterThan 1 }
            open.close()
        }
    }

    test("nobody leads a page to a server the policy does not name").config(enabled = isEngineTest) {
        QuietHost().use { hidden ->
            WebHost(mapOf(WAY to "${WebHost.TO}${hidden.origin}$ROOT")).use { guide ->
                val way = guide.origin + WAY
                val leading = LEADING + LEADING_WITHOUT_SCRIPT.takeUnless { system == "Windows" }.orEmpty()
                val html = "<!doctype html><title>Leading</title>" + leading.replace(oldValue = "%way%", newValue = way)
                val headers = mapOf("Link" to "<$way>; rel=prefetch")
                WebHost(pages = mapOf(ROOT to html), headers = headers).use { foreign ->
                    val files = OwnFiles(mapOf(START to html))
                    val page = openedPage(WebOptions(policy = allowing(foreign, guide), resources = files))
                    val address = WebContent.of(foreign.origin + ROOT).shouldNotBeNull()
                    val contents = mapOf(
                        WebOrigin.Application to WebContent.Resource(START),
                        WebOrigin.Text to WebContent.Text(html),
                        originOf(foreign) to address,
                    )

                    contents.forEach { [origin, content] ->
                        guide.asked.clear()
                        page.shown(content)
                        page.becomes { state -> state.title == "Leading" }
                        page.waits(origin)
                        guide.asked.size shouldBeGreaterThan 1
                    }
                    page.close()
                }
            }
            hidden.visits.get() shouldBe 0
        }
    }

    test("a click of a script connects to nobody the policy does not name").config(enabled = isEngineTest) {
        QuietHost().use { hidden ->
            val html = CLICKING.replace(oldValue = "%host%", newValue = hidden.origin)
            WebHost(mapOf(ROOT to html)).use { foreign ->
                val policy = webPolicy {
                    pages { allowInsecure(foreign.origin) }
                    resources { allowAnySecure() }
                }
                val files = OwnFiles(mapOf(START to html))
                val address = WebContent.of(foreign.origin + ROOT).shouldNotBeNull()
                val contents = mapOf(
                    WebOrigin.Application to WebContent.Resource(START),
                    WebOrigin.Text to WebContent.Text(html),
                    originOf(foreign) to address,
                )

                listOf(allowing(foreign), policy).forEach { rules ->
                    val page = openedPage(WebOptions(policy = rules, resources = files))
                    contents.forEach { [origin, content] ->
                        page.shown(content)
                        page.becomes { state -> state.title == "Clicking" }
                        page.waits(origin)
                    }
                    page.close()
                }
            }
            hidden.visits.get() shouldBe 0
        }
    }

    test("the address is always the one of the page that is shown").config(enabled = isEngineTest) {
        val pages = mapOf(ROOT to "<title>One</title>", "/other" to "<title>Other</title>")
        WebHost(pages).use { host ->
            val page = openedPage(WebOptions(allowing(host)))

            page.shown(host.origin + ROOT)
            page.run("history.pushState(null, '', '/deep?x=1')", originOf(host))
            page.becomes { state -> state.address?.path == "/deep?x=1" }.title shouldBe "One"
            page.run("location.replace('/other')", originOf(host))
            page.becomes { state -> state.title == "Other" }.address?.path shouldBe "/other"
            page.close()
        }
    }

    test("a page that takes back its wishes, leaves or closes gets nothing twice").config(enabled = isEngineTest) {
        val gate = CompletableDeferred<Unit>()
        val slow = List(HANGING) { number -> "<script async src='slow$number.js'></script>" }
        val waiting = "$HOME${slow.joinToString("")}<script src='slow.js'></script><p>never shown</p>"
        val files = OwnFiles(pages = mapOf(START to HOME, "slow.txt" to "x", "waiting.html" to waiting), gate = gate)
        val page = openedPage(WebOptions(resources = files))
        page.shown(WebContent.Resource(START))
        val aborted = "const end = new AbortController(); const all = [1, 2, 3].map(() => " +
            "fetch('slow.txt', { signal: end.signal })); setTimeout(() => end.abort(), 100); await Promise.all(all)"

        page.run(attempt(aborted), WebOrigin.Application) shouldBe REFUSED
        page.load(WebContent.Resource("waiting.html"))
        eventually(patience) { files.asked.count { path -> path.endsWith(".js") } shouldBe PARALLEL }
        withTimeout(soon) { page.shown(WebContent.Resource(START)) }
        val before = files.asked.size
        page.run("fetch('slow.txt')", WebOrigin.Application) shouldBe "null"
        eventually(patience) { files.asked.size shouldBe before + 1 }
        gate.complete(Unit)
        page.run("return (await fetch('slow.txt')).status", WebOrigin.Application) shouldBe "200"
        page.run("for (let i = 0; i < 9; i += 1) fetch('slow.txt')", WebOrigin.Application)

        page.close()
    }

    test("a page that writes itself anew keeps its bridge").config(enabled = isEngineTest) {
        val heard = ConcurrentLinkedQueue<String>()
        val bridge = webBridge {
            on("double") { message -> message.text + message.text }
            on("heard") { message -> message.text.also(heard::add) }
        }
        val files = OwnFiles(mapOf(START to HOME))
        val page = openedPage(WebOptions(resources = files, bridge = bridge))
        page.shown(WebContent.Resource(START))
        val script = "document.open(); document.write('<title>New</title>'); document.close(); " +
            "for (let i = 0; i < 100; i += 1) globalThis.waste = new Array(200000).fill(i); " +
            "await new Promise(done => setTimeout(done, 500)); kiro.tell('heard', await kiro.ask('double', 'ab'))"

        page.run(script, WebOrigin.Application) shouldBe "null"

        eventually(patience) { heard.toList() shouldContain "abab" }
        page.close()
    }

    test("a message arrives whole, whatever its letters are").config(enabled = isEngineTest) {
        val heard = ConcurrentLinkedQueue<String>()
        val bridge = webBridge { on("heard") { message -> message.text.also(heard::add) } }
        val page = openedPage(WebOptions(resources = OwnFiles(mapOf(START to HOME)), bridge = bridge))
        page.shown(WebContent.Resource(START))

        page.run("""kiro.tell('heard', 'a\u0000b\ud800c\r\n\u{1f600}')""", WebOrigin.Application) shouldBe "null"

        eventually(patience) { heard.toList() shouldContainExactly listOf("a\u0000b\ufffdc\r\n\ud83d\ude00") }
        page.close()
    }

    test("a question of a foreign frame never carries the name of the page").config(enabled = isEngineTest) {
        val asking = "<script>confirm('Password?'); parent.postMessage('asked', '*')</script>"
        WebHost(mapOf(ROOT to asking)).use { foreign ->
            val own = "$HOME<script>onmessage = () => { document.title = 'Asked' }</script>" +
                "<iframe src='${foreign.origin}/'></iframe>"
            val files = OwnFiles(mapOf(START to own))
            val page = openedPage(WebOptions(policy = allowing(foreign), resources = files))

            page.load(WebContent.Resource(START))
            val state = page.becomes { state -> state.dialog != null || state.title == "Asked" }

            state.dialog?.origin shouldNotBe WebOrigin.Application
            state.dialog?.dismiss()
            page.becomes { later -> later.title == "Asked" }
            page.close()
        }
    }

    test("a page that asks without end can be silenced and closed").config(enabled = isEngineTest) {
        val page = openedPage(WebOptions())

        page.load(WebContent.Text("<title>Loop</title><script>while (true) alert('again')</script>"))
        page.becomes { state -> state.dialog?.isRepeated == false }.dialog?.accept()
        page.becomes { state -> state.dialog?.isRepeated == true }.dialog?.silence()

        page.becomes { state -> state.dialog == null }
        withTimeout(patience) { page.close() }
    }

    test("a page opens without a rule for what it loads").config(enabled = isEngineTest) {
        WebHost(mapOf("/b.js" to "document.title += ' and b'")).use { other ->
            val html = "<title>A</title><script src='${other.origin}/b.js'></script><script src='/a.js'></script>"
            WebHost(mapOf(ROOT to html, "/a.js" to "document.title += ' and a'")).use { host ->
                val policy = webPolicy {
                    pages { allowInsecure(host.origin) }
                    resources { allowInsecure(other.origin) }
                }
                val page = openedPage(WebOptions(policy))

                page.shown(host.origin + ROOT)

                page.becomes { state -> state.title == "A and b" }
                host.asked.toList() shouldNotContain "/a.js"
                page.close()
            }
        }
    }

    test("a page that is sent elsewhere says so").config(enabled = isEngineTest) {
        WebHost(mapOf(ROOT to HOME)).use { hidden ->
            WebHost(mapOf(ROOT to "${WebHost.TO}${hidden.origin}/")).use { host ->
                val page = openedPage(WebOptions(allowing(host)))

                page.load(WebContent.of(host.origin + ROOT).shouldNotBeNull())

                val failure = page.becomes { state -> state.failure != null }.failure
                failure?.reason shouldBe WebFailureReason.NotAllowed
                hidden.asked.shouldBeEmpty()
                page.close()
            }
        }
    }
})
