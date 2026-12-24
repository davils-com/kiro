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

package com.davils.kiro.platform.web.drive.internal.macos

import com.davils.kiro.platform.web.drive.internal.ApplicationIdentity
import com.davils.kiro.platform.web.policy.WebProfile

internal object WebKitProfiles {
    private const val PACKAGE: String = "jpackage.app-path"

    fun idOf(profile: WebProfile.Stored, property: (String) -> String? = System::getProperty): String {
        val owner = ApplicationIdentity.current(property).takeIf { property(PACKAGE) == null }
        return ApplicationIdentity.of("${owner.orEmpty()}:${profile.name}")
    }
}
