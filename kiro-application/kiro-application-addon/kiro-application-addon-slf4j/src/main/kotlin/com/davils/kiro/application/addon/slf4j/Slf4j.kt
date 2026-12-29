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

package com.davils.kiro.application.addon.slf4j

import com.davils.kaddon.core.addon.Addon
import com.davils.kaddon.core.addon.Unconfigured
import com.davils.kaddon.core.addon.UnconfiguredBuilder
import com.davils.kaddon.core.addon.createAddon
import com.davils.kheck.slf4j.Slf4jBridge
import com.davils.kiro.application.addon.logging.Logging
import com.davils.kiro.application.addon.slf4j.internal.BridgeOwner

private const val ID: String = "com.davils.kiro.slf4j"

/**
 * Writes what libraries log through SLF4J into the logging of the application, installed next to `Logging` with
 * `install(Slf4j)`; its id is `com.davils.kiro.slf4j`.
 *
 * SLF4J finds its provider on the class path and keeps it for the whole process, so this module belongs only into an
 * application without another provider, such as Logback. Records written before the addon starts are kept, up to
 * 1 024, and handed over when it does. The levels, the redaction and the sinks are those of `Logging`, with the name
 * of the SLF4J logger as the name of the logger.
 *
 * The bridge exists once per process: when several applications run in one, it writes into the logging of the one
 * that started last, and the stop of another one leaves it alone.
 *
 * Its instance is the [Slf4jBridge] of kheck, which tells how many early records were lost.
 *
 * @since 1.0.0
 */
public val Slf4j: Addon<UnconfiguredBuilder, Unconfigured, Slf4jBridge> = createAddon(id = ID) {
    val logging = requires(Logging)
    val owner = BridgeOwner()
    start {
        owner.attach(logging.get())
        Slf4jBridge
    }
    stop { _ -> owner.detach() }
}
