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

@file:OptIn(DavilsInternal::class)

package com.davils.kiro.platform.web.drive.internal.macos

import com.davils.kiro.platform.foreign.Foreign
import com.davils.kiro.platform.foreign.macos.Completions
import com.davils.kiro.platform.foreign.macos.ObjectiveC
import com.davils.kiro.platform.web.fixture.FakeHost
import com.davils.kiro.platform.web.fixture.isEngineTest
import com.davils.kiro.platform.web.fixture.isMac
import com.davils.kiro.platform.web.policy.WebPermission
import com.davils.kore.core.annotation.DavilsInternal
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldNotBeEmpty
import io.kotest.matchers.shouldBe
import java.lang.foreign.Arena
import java.lang.foreign.MemorySegment
import java.lang.foreign.SymbolLookup
import java.lang.foreign.ValueLayout

private const val RUNTIME: String = "/usr/lib/libobjc.A.dylib"

private const val SCREEN: String =
    "_webView:requestDisplayCapturePermissionForOrigin:initiatedByFrame:withSystemAudio:decisionHandler:"

private const val PLACE: String = "webView:requestGeolocationPermissionForOrigin:initiatedByFrame:decisionHandler:"

private const val ENTRY: Long = 16

private const val LONGEST: Long = 400

private val refusedByWebKit: Set<String> = setOf(
    "_webView:requestGeolocationPermissionForFrame:decisionHandler:",
    "_webView:requestGeolocationPermissionForOrigin:initiatedByFrame:decisionHandler:",
    "_webView:requestNotificationPermissionForSecurityOrigin:decisionHandler:",
)

private val unknownToMacs: Set<String> = setOf(
    "webView:requestDeviceOrientationAndMotionPermissionForOrigin:initiatedByFrame:decisionHandler:",
    "_webView:requestPermissionForXRSessionOrigin:mode:grantedFeatures:consentRequiredFeatures:" +
        "consentOptionalFeatures:completionHandler:",
    "_webView:requestPermissionForXRSessionOrigin:mode:grantedFeatures:consentRequiredFeatures:" +
        "consentOptionalFeatures:requiredFeaturesRequested:optionalFeaturesRequested:completionHandler:",
)

private val askedAsMicrophone: Set<String> = setOf(
    "_webView:requestSpeechRecognitionPermissionForOrigin:decisionHandler:",
)

private fun questionsIn(protocol: String): List<String> = Arena.ofConfined().use { arena ->
    val runtime = SymbolLookup.libraryLookup(RUNTIME, Arena.global())
    val name = arena.allocateFrom(protocol)
    val found = Foreign.pointer(runtime.find("objc_getProtocol").orElseThrow(), listOf(name))
    val count = arena.allocate(ValueLayout.JAVA_INT)
    val describe = runtime.find("protocol_copyMethodDescriptionList").orElseThrow()
    val list = Foreign.pointer(describe, listOf(found, 0, 1, count))
    val table = list.reinterpret(count.get(ValueLayout.JAVA_INT, 0L) * ENTRY)
    val names = List(count.get(ValueLayout.JAVA_INT, 0L)) { index ->
        val selector = table.get(ValueLayout.ADDRESS, index * ENTRY)
        selector.reinterpret(LONGEST).getString(0L)
    }
    val free = runtime.find("free").orElseThrow()
    Foreign.run(free, listOf(list))
    names.filter { method -> "Permission" in method && "request" in method }
}

private fun delegateOf(host: FakeHost): MemorySegment = WebKitDelegate.create(
    WebKitListener(
        navigation = WebKitNavigation(host = host, view = { MemorySegment.NULL }, onKeyboard = {}),
        content = WebKitContent(host = host, tasks = WebKitTasks(host)),
    ),
)

class WebKitDelegateTest : FunSpec({
    test("every question of WebKit for a permission is answered or known").config(enabled = isMac && isEngineTest) {
        val open = MainThread.run {
            val _ = WebKit.type("WKWebView")
            val delegate = delegateOf(FakeHost())
            val questions = listOf("WKUIDelegate", "WKUIDelegatePrivate").flatMap(::questionsIn)
            questions.shouldNotBeEmpty()
            questions.filterNot { question -> WebKit.isAble(receiver = delegate, message = question) }
        }

        val known = refusedByWebKit + unknownToMacs + askedAsMicrophone
        (open.toSet() - known).shouldBeEmpty()
    }

    test("nobody gets a picture of the screen, and the policy says who gets the place")
        .config(enabled = isMac && isEngineTest) {
            val host = FakeHost()
            val answers = mutableListOf<Long>()
            MainThread.run {
                val delegate = delegateOf(host)
                val handlers = List(2) { Completions.of { decision, _ -> answers += decision.address() } }
                val nobody = MemorySegment.NULL
                ObjectiveC.tell(delegate, SCREEN, nobody, nobody, nobody, WebKit.flag(true), handlers.first())
                ObjectiveC.tell(delegate, PLACE, nobody, nobody, nobody, handlers.last())
                WebKitDelegate.dispose(delegate)
            }

            answers.first() shouldBe 0L
            answers.last() shouldBe 1L
            host.wishes.map { [permission, _] -> permission }.distinct() shouldBe listOf(WebPermission.Location)
        }
})
