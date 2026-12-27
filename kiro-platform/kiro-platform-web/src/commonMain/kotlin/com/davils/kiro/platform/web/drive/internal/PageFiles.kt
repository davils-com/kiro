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
import com.davils.kiro.platform.web.engine.WebOptions
import com.davils.kiro.platform.web.resource.WebResource
import com.davils.kiro.platform.web.resource.internal.ResourcePath
import com.davils.kore.core.failure.attempted
import kotlinx.coroutines.Job
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.getAndUpdate
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.job
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.io.bytestring.encodeToByteString
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds
import kotlin.uuid.Uuid

internal class PageFiles(options: WebOptions, isNamingFrames: Boolean = false) {
    private val resources = options.resources
    private val security = ContentSecurity(policy = options.policy, isNamingFrames = isNamingFrames)
    private val texts = MutableStateFlow(TextShelf())
    private val room = Semaphore(PARALLEL)
    private val desk = Semaphore(PARALLEL)
    private val coming = MutableStateFlow<List<String>>(emptyList())
    private val next = MutableStateFlow<String?>(null)
    private val document = MutableStateFlow<Job?>(null)

    fun addressOf(path: String): WebAddress =
        WebAddress(origin = WebOrigin.Application, path = "/${ResourcePath.written(path)}")

    fun keep(html: String): WebAddress {
        val text = WebResource.of(path = "text.html", bytes = html.encodeToByteString())
        val name = Uuid.random().toHexString()
        texts.update { found -> found.with(name = name, text = text) }
        return WebAddress(origin = WebOrigin.Text, path = "/$name")
    }

    fun expect(address: String) {
        next.value = PageJump.documentOf(address)
    }

    fun announce(address: String) {
        coming.update { found -> (found + PageJump.documentOf(address)).takeLast(COMING) }
    }

    suspend fun serve(address: String, onFound: suspend (ServedFile) -> Unit) {
        val place = PageJump.documentOf(address)
        val isNext = next.compareAndSet(expect = place, update = null)
        if (!isNext) return laneOf(place).withPermit { onFound(find(WebAddress.parse(address))) }
        coroutineScope {
            document.getAndUpdate { coroutineContext.job }?.cancel()
            onFound(find(WebAddress.parse(address)))
        }
    }

    fun clear() {
        texts.value = TextShelf()
    }

    private fun laneOf(place: String): Semaphore {
        val announced = coming.getAndUpdate { found -> found - place }
        return desk.takeIf { place in announced } ?: room
    }

    private suspend fun find(address: WebAddress?): ServedFile {
        val origin = address?.origin ?: WebOrigin.Text
        val name = address?.path.orEmpty()
        val document = PageJump.documentOf(name).substringBefore('?')
        val text = texts.value.find(document.removePrefix("/")).takeIf { origin == WebOrigin.Text }
        val path = ResourcePath.of(name).takeIf { origin == WebOrigin.Application }
        val resource = text ?: path?.let { found -> file(found) }
        return ServedFile(resource = resource, security = security.headerOf(origin))
    }

    private suspend fun file(path: String): WebResource? {
        val resource = attempted { withTimeoutOrNull(patience) { resources.find(path) } }
        return resource.getOrNull()?.takeIf { file -> file.bytes.size <= LARGEST }
    }

    private companion object {
        const val LARGEST: Int = 64 * 1_048_576
        const val PARALLEL: Int = 4
        const val COMING: Int = 16
        val patience: Duration = 30.seconds
    }
}
