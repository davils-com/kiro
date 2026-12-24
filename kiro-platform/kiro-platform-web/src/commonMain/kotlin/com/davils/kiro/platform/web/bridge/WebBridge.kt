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

package com.davils.kiro.platform.web.bridge

import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.collection.immutableMap

/**
 * What pages can ask the application.
 *
 * A page calls `await kiro.ask("save", text)` or `kiro.tell("save", text)`, and hears messages of the application with
 * `kiro.on("saved", listener)`. Only pages of the application itself and of the origins the policy names for the bridge
 * have `kiro`, and only outside of frames.
 *
 * @since 1.0.0
 */
public class WebBridge internal constructor(handlers: Map<String, WebHandler>) {
    internal val handlers: Map<String, WebHandler> = handlers.immutableMap()

    /**
     * The names a page can use.
     *
     * @since 1.0.0
     */
    public val names: Set<String> get() = handlers.keys

    override fun toString(): String = "WebBridge(names=$names)"

    /**
     * Holds the empty bridge.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * Answers nothing.
         *
         * @since 1.0.0
         */
        public val None: WebBridge = WebBridge(emptyMap())
    }
}

/**
 * Describes what pages can ask the application.
 *
 * @param block names the messages and answers them.
 * @return the bridge.
 * @since 1.0.0
 */
public fun webBridge(block: WebBridgeBuilder.() -> Unit): WebBridge {
    val builder = WebBridgeBuilder().apply(block)
    return builder.build()
}
