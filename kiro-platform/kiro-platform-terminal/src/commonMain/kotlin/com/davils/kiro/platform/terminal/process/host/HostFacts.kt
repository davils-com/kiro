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

package com.davils.kiro.platform.terminal.process.host

/**
 * What the search for shells and the start of one know of the computer.
 *
 * @property system the operating system.
 * @property environment the variables of the environment of this process.
 * @property home the absolute path of the home folder of the person.
 * @property language the language and the region as a system names them, such as `de_DE`.
 * @property hostName the name of the computer in its network, or `null` when nobody knows it.
 * @constructor Holds the facts.
 * @since 1.0.0
 */
public class HostFacts(
    public val system: TerminalSystem,
    public val environment: Map<String, String>,
    public val home: String,
    public val language: String,
    public val hostName: String? = null,
) {
    /**
     * Whether a name a shell tells stands for this computer.
     *
     * A name with its domain and one without it are the same. No name and `localhost` stand for this computer too.
     *
     * @param host the name, or `null` when the shell told none.
     * @return whether it is this computer.
     * @since 1.0.0
     */
    public fun isHere(host: String?): Boolean {
        if (host.isNullOrEmpty() || host == "localhost") return true
        val own = hostName?.substringBefore('.')
        return host.substringBefore('.').equals(own, ignoreCase = true)
    }

    /**
     * Shows the system and nothing of the person.
     *
     * @return the facts as text.
     * @since 1.0.0
     */
    override fun toString(): String = "HostFacts($system)"
}
