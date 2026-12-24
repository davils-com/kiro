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
import com.davils.kiro.platform.web.engine.WebOptions
import com.davils.kiro.platform.web.policy.WebPermission
import kotlinx.coroutines.CoroutineScope

internal interface DriverHost {
    val options: WebOptions
    val scope: CoroutineScope

    fun allows(request: NavigationRequest): Boolean

    fun hears(origin: WebOrigin?): Boolean

    fun grants(permission: WebPermission, origin: WebOrigin?): Boolean

    fun onEvent(event: DriverEvent)

    suspend fun serve(address: String, onFound: suspend (ServedFile) -> Unit)
}
