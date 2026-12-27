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
import com.davils.kiro.platform.web.address.WebOrigin
import com.davils.kiro.platform.web.policy.WebPolicy

internal class NavigationGate(private val policy: WebPolicy) {
    fun allows(request: NavigationRequest, isOwn: Boolean): Boolean {
        val address = WebAddress.parse(request.address)
        if (address != null) return allows(origin = address.origin, request = request, isOwn = isOwn)
        val document = PageJump.documentOf(request.address)
        val isEmpty = document == BLANK || document == INSIDE
        val isInline = !request.isMainFrame && INLINE.any(request.address::startsWith)
        val isBlank = isEmpty && !request.isNewWindow
        return isBlank || isInline
    }

    fun hears(origin: WebOrigin): Boolean = origin == WebOrigin.Application || policy.bridge.covers(origin)

    fun offers(address: WebAddress): Boolean = policy.downloads.covers(address.origin)

    private fun allows(origin: WebOrigin, request: NavigationRequest, isOwn: Boolean): Boolean {
        if (origin.scheme != WebOrigin.SCHEME) return policy.pages.covers(origin)
        val isKnown = origin == WebOrigin.Application || origin == WebOrigin.Text
        val isInside = request.isReturning || request.source == WebOrigin.Application
        val isAsked = isInside && !request.isRedirected
        return isKnown && (isOwn || isAsked)
    }

    private companion object {
        const val BLANK: String = "about:blank"
        const val INSIDE: String = "about:srcdoc"
        val INLINE: List<String> = listOf("data:", "blob:")
    }
}
