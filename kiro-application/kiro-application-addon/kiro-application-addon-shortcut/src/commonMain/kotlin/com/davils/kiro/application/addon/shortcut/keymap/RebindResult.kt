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

package com.davils.kiro.application.addon.shortcut.keymap

import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.collection.immutableList

/**
 * How a change of bindings through a [Keymap] ended.
 *
 * @since 1.0.0
 */
public sealed interface RebindResult {
    /**
     * The bindings apply and are kept.
     *
     * @since 1.0.0
     */
    public object Applied : RebindResult {
        override fun toString(): String = "Applied"
    }

    /**
     * Nothing changed, because the bindings would not work or would take the keys of another action.
     *
     * @param findings the conflicts and problems, as [Keymap.check] tells them.
     * @since 1.0.0
     */
    public class Refused internal constructor(findings: List<KeymapFinding>) : RebindResult {
        /**
         * The conflicts and problems.
         *
         * @since 1.0.0
         */
        public val findings: List<KeymapFinding> = findings.immutableList()

        override fun toString(): String = "Refused(findings=${findings.size})"
    }

    /**
     * Nothing changed, because an administrator enforces the bindings of the action.
     *
     * @since 1.0.0
     */
    public object Enforced : RebindResult {
        override fun toString(): String = "Enforced"
    }

    /**
     * Nothing changed, because the keymap has no such action.
     *
     * @since 1.0.0
     */
    public object UnknownAction : RebindResult {
        override fun toString(): String = "UnknownAction"
    }

    /**
     * Nothing changed, because the store did not take the change.
     *
     * @since 1.0.0
     */
    public object NotStored : RebindResult {
        override fun toString(): String = "NotStored"
    }
}
