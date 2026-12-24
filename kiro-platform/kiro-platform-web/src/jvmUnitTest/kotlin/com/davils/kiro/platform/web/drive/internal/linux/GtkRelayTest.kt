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

package com.davils.kiro.platform.web.drive.internal.linux

import com.davils.kiro.platform.web.drive.internal.ScriptText
import com.davils.kiro.platform.web.drive.internal.remote.RemoteSetup
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain

class GtkRelayTest : FunSpec({
    test("a page speaks to the relay, and only the relay speaks to the engine") {
        GtkDialect.connect shouldContain "kiro:join"
        GtkDialect.connect shouldContain RemoteSetup.RECEIVE
        GtkDialect.connect shouldNotContain "webkit"
        GtkDialect.relay shouldContain "webkit.messageHandlers.kiro"
    }

    test("the relay says where it is, whatever the page claims") {
        GtkDialect.relay shouldContain "const here = ${ScriptText.HERE};"
        GtkDialect.here shouldBe ScriptText.HERE
        GtkDialect.relay shouldContain "detail.length <= 1048576"
    }

    test("scripts reach the engine as they are") {
        GtkDialect.evaluation("return 1;") shouldBe "return 1;"
        GtkDialect.search(text = "a", isBackward = true) shouldBe "a"
    }
})
