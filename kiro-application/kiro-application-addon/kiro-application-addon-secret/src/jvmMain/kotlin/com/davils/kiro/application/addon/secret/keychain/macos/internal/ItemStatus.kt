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
package com.davils.kiro.application.addon.secret.keychain.macos.internal

internal object ItemStatus {
    const val SUCCESS: Int = 0

    const val NOT_FOUND: Int = -25_300

    const val NO_ENTITLEMENT: Int = -34_018

    const val NOT_AVAILABLE: Int = -25_291

    const val NO_DEFAULT: Int = -25_307

    const val NO_INTERACTION: Int = -25_308

    const val WRONG_PASSWORD: Int = -25_293

    const val CANCELLED: Int = -128
}
