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

import com.davils.kiro.platform.foreign.builtOn
import com.davils.kiro.platform.foreign.macos.ObjectiveC
import com.davils.kiro.platform.foreign.releaseAll
import com.davils.kiro.platform.web.address.WebOrigin
import com.davils.kiro.platform.web.drive.internal.BridgeScript
import com.davils.kiro.platform.web.policy.WebPolicy
import com.davils.kiro.platform.web.policy.WebProfile
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.annotation.DavilsPlatformBinding
import com.davils.kore.core.failure.isolated
import java.lang.foreign.MemorySegment

@DavilsPlatformBinding
internal class WebKitSetup(
    private val policy: WebPolicy,
    private val delegate: MemorySegment,
    private val filter: MemorySegment,
) {
    fun webView(): MemorySegment {
        val configuration = ObjectiveC.autoreleased(WebKit.create("WKWebViewConfiguration"))
        ObjectiveC.tell(configuration, "setWebsiteDataStore:", storeOf(policy.profile))
        ObjectiveC.tell(
            configuration,
            "setURLSchemeHandler:forURLScheme:",
            delegate,
            ObjectiveC.string(WebOrigin.SCHEME),
        )
        restrict(configuration)
        connect(ObjectiveC.ask(configuration, "userContentController"))
        val allocated = ObjectiveC.ask(WebKitKeys.type, "alloc")
        val view = ObjectiveC.ask(allocated, CREATE, 0.0, 0.0, WIDTH, HEIGHT, configuration)
        builtOn({ abandon(view) }) { listen(view) }
        return view
    }

    private fun abandon(view: MemorySegment) {
        releaseAll({ release(view = view, delegate = delegate) }, { ObjectiveC.release(view) })
    }

    private fun restrict(configuration: MemorySegment) {
        val preferences = ObjectiveC.ask(configuration, "preferences")
        ObjectiveC.tell(preferences, "setJavaScriptCanOpenWindowsAutomatically:", WebKit.flag(false))
        WebKitFeatures.closeAhead(preferences)
        if (!policy.resources.isAnySecure) WebKitFeatures.closeSideways(preferences)
        val pages = ObjectiveC.ask(configuration, "defaultWebpagePreferences")
        ObjectiveC.tell(pages, "setAllowsContentJavaScript:", WebKit.flag(policy.isScriptAllowed))
    }

    private fun connect(controller: MemorySegment) {
        ObjectiveC.tell(controller, "addContentRuleList:", filter)
        ObjectiveC.tell(controller, "addScriptMessageHandler:name:", delegate, ObjectiveC.string(CHANNEL))
        if (!policy.resources.isAnySecure) start(controller = controller, source = WITHOUT, isEverywhere = true)
        val bridge = BridgeScript.of(rules = policy.bridge, connect = CONNECT)
        start(controller = controller, source = bridge, isEverywhere = false)
    }

    private fun start(controller: MemorySegment, source: String, isEverywhere: Boolean) {
        val script = ObjectiveC.ask(
            ObjectiveC.ask(WebKit.type("WKUserScript"), "alloc"),
            "initWithSource:injectionTime:forMainFrameOnly:",
            ObjectiveC.string(source),
            0L,
            WebKit.flag(!isEverywhere),
        )
        ObjectiveC.tell(controller, "addUserScript:", ObjectiveC.autoreleased(script))
    }

    private fun listen(view: MemorySegment) {
        ObjectiveC.tell(view, "setNavigationDelegate:", delegate)
        ObjectiveC.tell(view, "setUIDelegate:", delegate)
        ObjectiveC.tell(view, "setAllowsLinkPreview:", WebKit.flag(false))
        val isInspectable = policy.isInspectable && WebKit.isAble(receiver = view, message = INSPECT)
        if (isInspectable) ObjectiveC.tell(view, INSPECT, WebKit.flag(true))
        observed.forEach { path ->
            val key = ObjectiveC.string(path)
            ObjectiveC.tell(view, "addObserver:forKeyPath:options:context:", delegate, key, 0L, MemorySegment.NULL)
        }
    }

    private fun storeOf(profile: WebProfile): MemorySegment {
        val stores = WebKit.type("WKWebsiteDataStore")
        if (profile !is WebProfile.Stored) return ObjectiveC.ask(stores, "nonPersistentDataStore")
        return ObjectiveC.ask(stores, STORE, WebKit.id(WebKitProfiles.idOf(profile)))
    }

    companion object {
        const val CHANNEL: String = "kiro"
        const val RECEIVE: String = "__kiroReceive"

        private const val CREATE: String = "initWithFrame:configuration:"
        private const val INSPECT: String = "setInspectable:"
        private const val STORE: String = "dataStoreForIdentifier:"
        private const val WITHOUT: String = "for (const name of " +
            "['RTCPeerConnection', 'webkitRTCPeerConnection', 'WebTransport']) delete globalThis[name];"
        private const val CONNECT: String = "(receive) => { " +
            "Object.defineProperty(globalThis, '$RECEIVE', { value: receive }); " +
            "const channel = webkit.messageHandlers.$CHANNEL; " +
            "return (text) => channel.postMessage(text); }"
        private const val WIDTH: Double = 800.0
        private const val HEIGHT: Double = 600.0

        private val observed: List<String> = listOf(
            "title",
            "loading",
            "estimatedProgress",
            "canGoBack",
            "canGoForward",
            "URL",
        )

        fun isKeeping(): Boolean = WebKit.isAble(receiver = WebKit.type("WKWebsiteDataStore"), message = STORE)

        fun release(view: MemorySegment, delegate: MemorySegment) {
            observed.forEach { path ->
                val _ = isolated {
                    ObjectiveC.tell(view, "removeObserver:forKeyPath:", delegate, ObjectiveC.string(path))
                }
            }
            releaseAll(
                { ObjectiveC.tell(view, "stopLoading") },
                { ObjectiveC.tell(view, "setNavigationDelegate:", MemorySegment.NULL) },
                { ObjectiveC.tell(view, "setUIDelegate:", MemorySegment.NULL) },
                { disconnect(view) },
            )
        }

        private fun disconnect(view: MemorySegment) {
            val controller = ObjectiveC.ask(ObjectiveC.ask(view, "configuration"), "userContentController")
            ObjectiveC.tell(controller, "removeScriptMessageHandlerForName:", ObjectiveC.string(CHANNEL))
        }
    }
}
