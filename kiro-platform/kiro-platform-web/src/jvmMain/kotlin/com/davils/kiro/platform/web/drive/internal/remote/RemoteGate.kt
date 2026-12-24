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

package com.davils.kiro.platform.web.drive.internal.remote

import com.davils.kiro.platform.web.address.WebAddress
import com.davils.kiro.platform.web.address.WebOrigin
import com.davils.kiro.platform.web.drive.internal.DriverHost
import com.davils.kiro.platform.web.drive.internal.NavigationRequest
import com.davils.kiro.platform.web.policy.WebPermission

internal class RemoteGate(private val host: DriverHost) {
    @Volatile
    private var restored: String? = null

    @Volatile
    private var requested: String? = null

    @Volatile
    private var here: WebOrigin? = null

    @Volatile
    private var present: Set<WebOrigin?> = setOf(null)

    fun onLoad(address: String, isRestored: Boolean) {
        requested = address
        restored = address.takeIf { isRestored }
    }

    fun onMoved(address: String) {
        here = originOf(address)
        present = setOf(here)
    }

    fun originOf(address: String): WebOrigin? = WebAddress.parse(address)?.origin

    fun askingOf(address: String): WebOrigin? = askersOf(address).singleOrNull()

    fun allows(address: String, stage: RemoteStage, flags: Int): Boolean {
        if (stage == RemoteStage.Resource) return reaches(address)
        val isRestored = address == restored && stage != RemoteStage.Frame
        if (isRestored) restored = null
        val isRequested = stage == RemoteStage.Anywhere && address == requested
        val request = NavigationRequest(
            address = address,
            source = here,
            isMainFrame = isRequested || stage in whole,
            isPersonal = flags and RemoteFlag.PERSONAL != 0,
            isReturning = isRestored || flags and RemoteFlag.RETURNING != 0,
            isRedirected = flags and RemoteFlag.REDIRECTED != 0,
            isNewWindow = stage == RemoteStage.Window,
        )
        val isAllowed = host.allows(request)
        if (isAllowed) admit(address)
        return isAllowed
    }

    fun serves(): Boolean = (present + here).any { origin -> origin?.scheme == WebOrigin.SCHEME }

    fun grants(wish: Int, address: String): Boolean {
        val wishes = permissions.filterKeys { bit -> wish and bit != 0 }.values
        return wishes.isNotEmpty() && askersOf(address).all { origin -> mayUse(origin = origin, wishes = wishes) }
    }

    private fun mayUse(origin: WebOrigin?, wishes: Collection<WebPermission>): Boolean =
        wishes.all { permission -> host.grants(permission = permission, origin = origin) }

    private fun askersOf(address: String): Set<WebOrigin?> =
        present.takeIf { address.isEmpty() } ?: setOf(originOf(address))

    private fun admit(address: String) {
        val origin = originOf(address) ?: return
        present = (present + origin).takeIf { origins -> origins.size <= ORIGINS } ?: setOf(null)
    }

    private fun reaches(address: String): Boolean {
        val rules = host.options.policy.resources
        return originOf(address)?.let(rules::covers) == true
    }

    private companion object {
        const val ORIGINS: Int = 64
        val whole: Set<RemoteStage> = setOf(RemoteStage.Page, RemoteStage.Window)
        val permissions: Map<Int, WebPermission> = mapOf(
            1 to WebPermission.Camera,
            2 to WebPermission.Microphone,
            4 to WebPermission.Location,
            8 to WebPermission.Notifications,
        )
    }
}
