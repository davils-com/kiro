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

package com.davils.kiro.platform.web.drive.internal.windows

import com.davils.kiro.platform.web.policy.WebPolicy
import com.davils.kiro.platform.web.policy.webPolicy
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain

private const val PEERS: String = "without(['RTCPeerConnection', 'webkitRTCPeerConnection', 'WebTransport']);"

class PolicyScriptTest : FunSpec({
    test("a foreign page is held to the rules for what it loads, sockets included") {
        val policy = webPolicy {
            pages { allow("https://docs.example.com") }
            resources {
                allow("https://live.example.com")
                allow("https://*.feed.example.com:8443")
            }
        }
        val script = PolicyScript.of(policy)

        script shouldContain "write(meta, 'content', \"default-src https://live.example.com wss://live.example.com " +
            "https://*.feed.example.com:8443 wss://*.feed.example.com:8443 data: blob:; "
        script shouldContain "; frame-src https://docs.example.com data: blob:\");"
        script shouldNotContain "%"
    }

    test("a page speaks to other computers without an address only where every secure one is allowed") {
        PolicyScript.of(webPolicy {}) shouldContain PEERS

        val policy: WebPolicy = webPolicy { resources { allowAnySecure() } }
        val script = PolicyScript.of(policy)

        script shouldNotContain PEERS
        script shouldContain "without([]);"
        script shouldContain "\"default-src https: wss: data: blob:; "
    }

    test("a page of the application has rules of its own, and what fails leaves no way out") {
        val script = PolicyScript.of(webPolicy {})

        script shouldContain "const isOwn = location.protocol === 'kiro:' || globalThis.origin === 'kiro://app';"
        script shouldContain "if (!isOwn) window[name]();"
        script shouldContain "without(['WebSocket', 'WebTransport', 'Worker', 'SharedWorker', "
    }
})
