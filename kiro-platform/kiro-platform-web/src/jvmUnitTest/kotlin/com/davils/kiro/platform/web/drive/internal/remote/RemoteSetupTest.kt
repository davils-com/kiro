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

package com.davils.kiro.platform.web.drive.internal.remote

import com.davils.kiro.platform.web.drive.internal.linux.GtkDialect
import com.davils.kiro.platform.web.drive.internal.windows.ChromiumDialect
import com.davils.kiro.platform.web.engine.WebOptions
import com.davils.kiro.platform.web.policy.WebPermission
import com.davils.kiro.platform.web.policy.WebProfile
import com.davils.kiro.platform.web.policy.webPolicy
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain

private const val TOOLS_AND_DEVICES: Int = 6
private const val SCRIPTS_AND_PEERS: Int = 9
private const val PLACE: String = "https://a.example.com"

private fun read(setup: RemoteSetup): RemoteReader {
    val message = setup.message()
    val reader = RemoteReader(message.copyOfRange(fromIndex = Int.SIZE_BYTES, toIndex = message.size))
    reader.byte() shouldBe RemoteCommand.Open.code
    return reader
}

class RemoteSetupTest : FunSpec({
    test("a page starts with scripts, without tools and without a folder") {
        val reader = read(RemoteSetup(options = WebOptions(), dialect = GtkDialect) { "never" })

        reader.number() shouldBe 1
        reader.text() shouldBe ""
        reader.text() shouldContain "block"
        val page = reader.text()
        page shouldContain RemoteSetup.RECEIVE
        page shouldNotContain "messageHandlers"
        reader.text() shouldContain "messageHandlers.kiro"
    }

    test("the policy decides over tools, devices and the folder") {
        val policy = webPolicy {
            isScriptAllowed = false
            isInspectable = true
            profile = WebProfile.Stored("maps")
            permit(WebPermission.Microphone) { allow(PLACE) }
        }
        val setup = RemoteSetup(options = WebOptions(policy), dialect = GtkDialect) { profile ->
            "/data/${profile.name}"
        }
        val reader = read(setup)

        reader.number() shouldBe TOOLS_AND_DEVICES
        reader.text() shouldBe "/data/maps"
    }

    test("a page speaks to other computers without an address only where every secure one is allowed") {
        val policy = webPolicy { pages { allowAnySecure() } }

        read(RemoteSetup(options = WebOptions(policy), dialect = GtkDialect) { "" }).number() shouldBe SCRIPTS_AND_PEERS
    }

    test("an engine that names the sender itself needs nobody in between") {
        val reader = read(RemoteSetup(options = WebOptions(), dialect = ChromiumDialect) { "" })

        reader.number() shouldBe 1
        reader.text() shouldBe ""
        reader.text() shouldContain "disable-blink-features"
        val page = reader.text()
        page shouldContain "Content-Security-Policy"
        page shouldContain "chrome.webview"
        reader.text() shouldBe ""
    }
})
