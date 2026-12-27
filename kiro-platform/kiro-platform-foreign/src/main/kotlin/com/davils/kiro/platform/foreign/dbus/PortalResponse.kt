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

package com.davils.kiro.platform.foreign.dbus

import com.davils.kore.core.annotation.DavilsInternal

/**
 * What the desktop portal answered after a person decided.
 *
 * @property code [GRANTED], [CANCELLED] or another number when the request ended otherwise.
 * @property results the results by their name.
 * @since 1.0.0
 */
@DavilsInternal
public class PortalResponse(public val code: Int, public val results: Map<String, Any?>) {
    override fun toString(): String = "PortalResponse(code=$code)"

    /**
     * The codes of a response and the ones that stand for no portal and for no answer.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The person agreed.
         *
         * @since 1.0.0
         */
        public const val GRANTED: Int = 0

        /**
         * The person cancelled.
         *
         * @since 1.0.0
         */
        public const val CANCELLED: Int = 1

        /**
         * The answer when no portal runs or it does not know what was asked.
         *
         * @since 1.0.0
         */
        public val Missing: PortalResponse = PortalResponse(code = -1, results = emptyMap())

        /**
         * The answer when the portal took the request, but the connection ended or the answer was unreadable or larger
         * than the connection takes. The person may have decided already, so nobody should ask again another way.
         *
         * @since 1.0.0
         */
        public val Lost: PortalResponse = PortalResponse(code = -2, results = emptyMap())
    }
}
