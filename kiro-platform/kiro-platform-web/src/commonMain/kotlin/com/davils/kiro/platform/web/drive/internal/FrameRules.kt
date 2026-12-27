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

package com.davils.kiro.platform.web.drive.internal

import com.davils.kiro.platform.web.address.WebOrigin
import com.davils.kiro.platform.web.policy.WebPermission
import com.davils.kiro.platform.web.policy.WebPolicy

internal class FrameRules(private val policy: WebPolicy) {
    private val security = ContentSecurity(policy)

    val content: String get() = security.frameOf()

    val host: String get() = security.hostOf()

    fun sandboxOf(origin: WebOrigin, here: String): String {
        val isApart = origin.scheme != WebOrigin.SCHEME && origin.toString() != here && !leadsTo(here)
        val rights = listOf("allow-forms", "allow-modals") + security.scripting()
        return (rights + listOfNotNull("allow-same-origin".takeIf { isApart })).joinToString(" ")
    }

    fun permissionsOf(origin: WebOrigin): String {
        val granted = features.filterKeys { permission -> policy.grants(permission = permission, origin = origin) }
        return granted.values.joinToString("; ") { feature -> "$feature $origin" }
    }

    private fun leadsTo(here: String): Boolean {
        val host = WebOrigin.parse(here) ?: return here.startsWith("http")
        return policy.pages.covers(host)
    }

    private companion object {
        val features: Map<WebPermission, String> = mapOf(
            WebPermission.Camera to "camera",
            WebPermission.Microphone to "microphone",
            WebPermission.Location to "geolocation",
        )
    }
}
