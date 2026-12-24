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

package com.davils.kiro.platform.web.fixture

import com.davils.kiro.platform.web.address.WebOrigin
import com.davils.kiro.platform.web.drive.internal.DriverEvent
import com.davils.kiro.platform.web.drive.internal.DriverHost
import com.davils.kiro.platform.web.drive.internal.NavigationRequest
import com.davils.kiro.platform.web.drive.internal.ServedFile
import com.davils.kiro.platform.web.engine.WebOptions
import com.davils.kiro.platform.web.policy.WebPermission
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import java.util.concurrent.ConcurrentLinkedQueue

internal class FakeHost(
    override val options: WebOptions = WebOptions(),
    dispatcher: CoroutineDispatcher = Dispatchers.Default,
) : DriverHost {
    override val scope: CoroutineScope = CoroutineScope(dispatcher)

    val requests: ConcurrentLinkedQueue<NavigationRequest> = ConcurrentLinkedQueue()

    val wishes: ConcurrentLinkedQueue<Pair<WebPermission, WebOrigin?>> = ConcurrentLinkedQueue()

    val events: ConcurrentLinkedQueue<DriverEvent> = ConcurrentLinkedQueue()

    override fun allows(request: NavigationRequest): Boolean {
        requests += request
        return "good" in request.address
    }

    override fun hears(origin: WebOrigin?): Boolean = origin == WebOrigin.Application

    override fun grants(permission: WebPermission, origin: WebOrigin?): Boolean {
        wishes += permission to origin
        return permission != WebPermission.Camera
    }

    override fun onEvent(event: DriverEvent) {
        events += event
    }

    override suspend fun serve(address: String, onFound: suspend (ServedFile) -> Unit) {
        val resource = options.resources.find(address.substringAfterLast('/'))
        onFound(ServedFile(resource = resource, security = SECURITY))
    }

    companion object {
        const val SECURITY: String = "default-src 'self'"
    }
}
