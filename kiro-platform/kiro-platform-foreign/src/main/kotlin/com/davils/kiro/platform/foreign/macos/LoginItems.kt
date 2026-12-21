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
 * The application as a login item of macOS, through `SMAppService.mainAppService` of macOS 13 and later. Every
 * function answers `null` or `false` instead of throwing when macOS refuses it or native access is not allowed.
 *
 * @since 1.0.0
 */
@DavilsInternal
public interface LoginItems {
    /**
     * Finds the bundle the process runs from, which `SMAppService` needs.
     *
     * @return the path of the bundle when the main bundle is an `.app` with an id and a valid code signature, or
     * `null`, such as for a development run on a plain JVM.
     * @since 1.0.0
     */
    public fun bundle(): String?

    /**
     * Reads the status of the application as a login item, `status` of `SMAppService`.
     *
     * @return the status, or `null` below macOS 13, without native access or for a number macOS does not name.
     * @since 1.0.0
     */
    public fun status(): LoginItemStatus?

    /**
     * Registers the application as a login item, `registerAndReturnError:`.
     *
     * @return whether macOS took it; it may still wait for the approval of the user.
     * @since 1.0.0
     */
    public fun register(): Boolean

    /**
     * Removes the application as a login item, `unregisterAndReturnError:`.
     *
     * @return whether macOS removed it.
     * @since 1.0.0
     */
    public fun unregister(): Boolean
}
