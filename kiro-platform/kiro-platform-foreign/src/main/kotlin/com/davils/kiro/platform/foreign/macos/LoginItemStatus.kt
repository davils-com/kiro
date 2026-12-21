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

package com.davils.kiro.platform.foreign.macos

import com.davils.kore.core.annotation.DavilsInternal

/**
 * The status of the application as a login item, `SMAppServiceStatus` of `SMAppService.h`.
 *
 * @property code the number of `SMAppServiceStatus`.
 * @since 1.0.0
 */
@DavilsInternal
public enum class LoginItemStatus(public val code: Long) {
    /**
     * `SMAppServiceStatusNotRegistered`: the application is no login item.
     *
     * @since 1.0.0
     */
    NotRegistered(code = 0),

    /**
     * `SMAppServiceStatusEnabled`: the application starts at the login of the user.
     *
     * @since 1.0.0
     */
    Enabled(code = 1),

    /**
     * `SMAppServiceStatusRequiresApproval`: the application is registered and waits for the user to approve it in the
     * settings of the system.
     *
     * @since 1.0.0
     */
    RequiresApproval(code = 2),

    /**
     * `SMAppServiceStatusNotFound`: macOS does not know the application as a login item.
     *
     * @since 1.0.0
     */
    NotFound(code = 3),
    ;

    /**
     * Finds statuses by their number.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * Finds the status of a number.
         *
         * @param code the number macOS answered.
         * @return the status, or `null` for a number `SMAppService.h` does not name.
         * @since 1.0.0
         */
        public fun of(code: Long): LoginItemStatus? = entries.firstOrNull { status -> status.code == code }
    }
}
