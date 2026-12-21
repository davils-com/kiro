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
 * [PackageIdentity] for tests.
 *
 * @property hasIdentity what [isPackaged] answers.
 * @constructor Creates the identity.
 * @since 1.0.0
 */
@DavilsInternal
public class FakePackageIdentity(@Volatile public var hasIdentity: Boolean? = false) : PackageIdentity {
    override fun isPackaged(): Boolean? = hasIdentity

    /**
     * Shows the answer.
     *
     * @return the identity as text.
     * @since 1.0.0
     */
    override fun toString(): String = "FakePackageIdentity(hasIdentity=${hasIdentity ?: "unknown"})"
}
