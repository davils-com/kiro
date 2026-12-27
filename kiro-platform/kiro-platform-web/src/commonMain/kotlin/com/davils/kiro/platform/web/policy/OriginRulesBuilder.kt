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

package com.davils.kiro.platform.web.policy

import com.davils.kore.core.annotation.DavilsDsl

/**
 * Names the origins that are allowed for one purpose.
 *
 * @since 1.0.0
 */
@DavilsDsl
public class OriginRulesBuilder internal constructor() {
    private val rules = mutableListOf<OriginRule>()
    private var isAnySecure: Boolean = false

    internal val isEmpty: Boolean get() = rules.isEmpty() && !isAnySecure

    /**
     * Allows an origin.
     *
     * @param origin the origin, such as `https://docs.example.com`. A star in front of the host, as in
     *   `*.example.com`, stands for every host below it. An IP address is written the way a browser writes it, such as
     *   `192.168.1.10` or `[2001:db8::1]`.
     * @throws IllegalArgumentException if this is no origin, or it speaks `http` to another device. See [allowInsecure].
     * @since 1.0.0
     */
    public fun allow(origin: String) {
        val rule = OriginRule.parse(origin)
        require(rule.isSecure) { "Anybody in between can change what '$origin' sends" }
        rules += rule
    }

    /**
     * Allows an origin that speaks `http`. Anybody on the way can read and change what it sends, so this is for devices
     * of a closed network that offer nothing better.
     *
     * macOS adds a rule of its own, App Transport Security: a server with a full name such as `plc.example.com` stays
     * out of reach, and its page ends in `WebFailureReason.NotAllowed`. An application that needs one names it in its
     * `Info.plist`, under `NSAppTransportSecurity` and `NSExceptionDomains`, with `NSExceptionAllowsInsecureHTTPLoads`.
     * Addresses such as `192.168.1.10` need no such entry.
     *
     * @param origin the origin with its scheme, such as the one of a controller in a plant.
     * @throws IllegalArgumentException if this is no origin.
     * @since 1.0.0
     */
    public fun allowInsecure(origin: String) {
        rules += OriginRule.parse(origin)
    }

    /**
     * Allows every origin that speaks `https`, the way a browser does.
     *
     * In a browser this can include the origin of the application itself. The pages of other origins then stand there
     * without cookies and storage, so that none of them can bring a page of that origin into its frame.
     *
     * @since 1.0.0
     */
    public fun allowAnySecure() {
        isAnySecure = true
    }

    internal fun build(): OriginRules = OriginRules(rules = rules, isAnySecure = isAnySecure)
}
