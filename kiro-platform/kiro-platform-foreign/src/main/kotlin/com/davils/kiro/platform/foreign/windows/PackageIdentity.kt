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

package com.davils.kiro.platform.foreign.windows

import com.davils.kore.core.annotation.DavilsInternal

/**
 * Whether the process runs with the identity of a package of Windows, such as an application installed through MSIX,
 * whose writes to the registry of the user are virtualized.
 *
 * @since 1.0.0
 */
@DavilsInternal
public fun interface PackageIdentity {
    /**
     * Tells whether the process has a package identity, `GetCurrentPackageFullName`.
     *
     * @return whether it has one, or `null` if Windows does not tell it or native access is not allowed.
     * @since 1.0.0
     */
    public fun isPackaged(): Boolean?
}
