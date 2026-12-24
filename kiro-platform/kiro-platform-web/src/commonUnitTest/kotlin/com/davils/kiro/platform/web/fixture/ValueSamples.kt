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

package com.davils.kiro.platform.web.fixture

import com.davils.kiro.platform.web.address.WebAddress
import com.davils.kiro.platform.web.address.WebOrigin
import com.davils.kiro.platform.web.bridge.WebMessage
import com.davils.kiro.platform.web.engine.WebCapabilities
import com.davils.kiro.platform.web.page.WebContent
import com.davils.kiro.platform.web.page.WebEvent
import com.davils.kiro.platform.web.page.WebFailure
import com.davils.kiro.platform.web.page.WebFailureReason
import com.davils.kiro.platform.web.page.WebPageState
import com.davils.kiro.platform.web.policy.OriginRule
import com.davils.kiro.platform.web.policy.WebPolicy
import com.davils.kiro.platform.web.policy.WebProfile
import com.davils.kiro.platform.web.policy.webPolicy
import com.davils.kiro.platform.web.resource.WebResource
import io.kotest.matchers.nulls.shouldNotBeNull
import kotlinx.io.bytestring.ByteString

private const val A: String = "https://a.com"
private const val A_PAGE: String = "https://a.com/1"
private const val B: String = "https://b.com"

internal object ValueSamples {
    val all: List<ValueSample> get() = listOf(places(), rules(), pages(), events()).flatten()

    private fun address(text: String): WebAddress = WebAddress.parse(text).shouldNotBeNull()

    private fun places(): List<ValueSample> {
        val one = address(A_PAGE)
        val message = WebMessage(origin = WebOrigin.Application, name = "a", text = "b")
        val other = WebMessage(origin = WebOrigin.Application, name = "a", text = "c")
        val same = WebMessage(origin = WebOrigin.Application, name = "a", text = "b")
        return listOf(
            ValueSample(A_PAGE, listOf(one, address(A_PAGE), address("https://a.com/2"))),
            ValueSample(A, listOf(one.origin, address(A).origin, WebOrigin.Text)),
            ValueSample("WebMessage", listOf(message, same, other)),
            ValueSample(
                "WebResource",
                listOf("a.css", "b.css", "a.js").map { path -> WebResource.of(path = path, bytes = ByteString(1)) },
            ),
        )
    }

    private fun rules(): List<ValueSample> {
        fun policy(origin: String): WebPolicy = webPolicy { pages { allow(origin) } }
        val stored = WebProfile.Stored("a")
        val able = WebCapabilities(isAvailable = true, engine = "a")
        return listOf(
            ValueSample("WebPolicy", listOf(policy(A), policy(A), policy(B))),
            ValueSample(
                "OriginRules",
                listOf(A, A, B).map { origin -> policy(origin).pages },
            ),
            ValueSample(
                A,
                listOf(A, A, B).map(OriginRule::parse),
            ),
            ValueSample("Stored", listOf(stored, WebProfile.Stored("a"), WebProfile.Stored("b"))),
            ValueSample(
                "WebCapabilities",
                listOf(able, WebCapabilities(isAvailable = true, engine = "a"), WebCapabilities()),
            ),
        )
    }

    private fun pages(): List<ValueSample> {
        val failure = WebFailure(reason = WebFailureReason.NotLoaded, detail = "a")
        val state = WebPageState(title = "a", failure = failure)
        return listOf(
            ValueSample("WebFailure", listOf(failure, WebFailure(failure.reason, "a"), WebFailure(failure.reason))),
            ValueSample("WebPageState", listOf(state, state.copy(), state.copy(zoom = 2f))),
            ValueSample(
                "Page",
                listOf(A, A, B).map { WebContent.Page(address(it)) },
            ),
            ValueSample("Resource", listOf("a", "a", "b").map(WebContent::Resource)),
            ValueSample("Text", listOf("a", "a", "b").map(WebContent::Text)),
        )
    }

    private fun blockedBy(origin: WebOrigin?): WebEvent =
        WebEvent.Blocked(address = "a", isPersonal = false, origin = origin)

    private fun events(): List<ValueSample> {
        val addresses = listOf(A, A, B).map(::address)
        return listOf(
            ValueSample("Loaded", addresses.map(WebEvent::Loaded)),
            ValueSample("WindowRequested", addresses.map(WebEvent::WindowRequested)),
            ValueSample("DownloadRequested", addresses.map { WebEvent.DownloadRequested(address = it, name = "a") }),
            ValueSample("Blocked", listOf("a", "a", "b").map { WebEvent.Blocked(address = it, isPersonal = true) }),
            ValueSample("Blocked(address=a", listOf(WebOrigin.Text, WebOrigin.Text, null).map(::blockedBy)),
        )
    }
}
