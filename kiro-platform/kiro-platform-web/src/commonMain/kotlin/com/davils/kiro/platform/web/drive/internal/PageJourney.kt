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
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

internal class PageJourney {
    private val own = MutableStateFlow<String?>(null)
    private val wanted = MutableStateFlow<WebAddress?>(null)
    private val moving = MutableStateFlow(false)
    private val heading = MutableStateFlow<WebAddress?>(null)
    private val missed = MutableStateFlow<WebAddress?>(null)

    val lost: WebAddress? get() = missed.value

    fun open(address: WebAddress) {
        moving.value = false
        missed.value = null
        wanted.value = address
        heading.value = address
    }

    fun ask(address: String?) {
        own.value = address
    }

    fun isOwn(request: NavigationRequest): Boolean =
        request.isMainFrame && !request.isRedirected && request.address == own.value

    fun isNext(request: NavigationRequest): Boolean {
        val isSent = request.isRedirected && wanted.value != null
        return request.isMainFrame && (isSent || isRewritten(request))
    }

    fun take(request: NavigationRequest) {
        own.update { address -> address?.takeUnless { asked -> asked == request.address } }
    }

    fun head(address: String) {
        heading.value = WebAddress.parse(address)
    }

    fun turnsBack(isLoading: Boolean): Boolean {
        val hasMoved = moving.value
        moving.value = isLoading
        return hasMoved && !isLoading && wanted.value != null
    }

    fun stay() {
        moving.value = false
        wanted.value = null
    }

    fun arrive() {
        stay()
        heading.value = null
        missed.value = null
    }

    fun fail() {
        lose(wanted.value ?: heading.value)
    }

    fun crash() {
        lose(wanted.value)
    }

    fun forget() {
        lose(null)
    }

    private fun isRewritten(request: NavigationRequest): Boolean {
        val asked = own.value?.let(WebAddress::parse)
        val isStarting = asked != null && !request.isRedirected && !request.isPersonal
        return isStarting && WebAddress.parse(request.address)?.origin == asked.origin
    }

    private fun lose(address: WebAddress?) {
        stay()
        missed.value = address
        heading.value = null
    }
}
