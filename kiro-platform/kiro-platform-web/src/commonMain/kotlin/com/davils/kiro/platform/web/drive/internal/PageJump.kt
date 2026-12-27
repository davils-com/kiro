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

import com.davils.kiro.platform.web.address.WebAddress

internal object PageJump {
    fun isInside(shown: WebAddress?, address: String): Boolean {
        val here = shown?.toString() ?: return false
        return '#' in address && documentOf(address) == documentOf(here)
    }

    fun isAsked(shown: WebAddress?, request: NavigationRequest): Boolean {
        val isElsewhere = !request.isMainFrame || request.isNewWindow || request.isFromFrame
        return !isElsewhere && !request.isRedirected && isInside(shown = shown, address = request.address)
    }

    fun documentOf(address: String): String = address.substringBefore('#')
}
