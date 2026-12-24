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

import com.davils.kiro.platform.web.resource.WebResource
import com.davils.kiro.platform.web.resource.WebResources
import kotlinx.coroutines.CompletableDeferred
import kotlinx.io.bytestring.encodeToByteString
import java.util.concurrent.ConcurrentLinkedQueue

internal class OwnFiles(private val pages: Map<String, String>, private val gate: CompletableDeferred<Unit>? = null) :
    WebResources {
    val asked: ConcurrentLinkedQueue<String> = ConcurrentLinkedQueue()

    override suspend fun find(path: String): WebResource? {
        asked += path
        if (path.startsWith("slow")) gate?.await()
        return pages[path]?.let { text -> WebResource.of(path = path, bytes = text.encodeToByteString()) }
    }
}
