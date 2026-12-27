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

import com.davils.kiro.platform.web.drive.internal.DriverHost
import com.davils.kiro.platform.web.drive.internal.ServedFile
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.launch
import java.util.concurrent.ConcurrentHashMap

internal class RemoteFiles(private val host: DriverHost, private val post: RemotePost) {
    private val wanted = ConcurrentHashMap<Int, RemoteFile>()
    private val pages = LinkedHashMap<String, Long>()
    private var last = 0L

    fun onNavigation(address: String) {
        val page = pageOf(address)
        val _ = pages.remove(page)
        pages[page] = last
        if (pages.size > PAGES) {
            val _ = pages.pollFirstEntry()
        }
    }

    fun onMoved(address: String) {
        val end = pages[pageOf(address)] ?: return
        val _ = pages.values.removeIf { place -> place <= end }
        val left = wanted.values.filter { file -> file.place <= end }
        left.sortedByDescending(RemoteFile::place).forEach { file -> file.serving?.cancel() }
    }

    fun onWanted(id: Int, address: String) {
        check(wanted.size < WANTED) { "The page wants too many files" }
        last += 1
        val file = RemoteFile(last)
        wanted[id] = file
        val serving = host.scope.launch(start = CoroutineStart.LAZY) {
            host.serve(address) { found ->
                post.deliver { file.takeIf(RemoteFile::claim)?.let { messageOf(id = id, file = found) } }
            }
        }
        file.serving = serving
        val _ = serving.invokeOnCompletion { finish(id = id, file = file) }
        val _ = serving.start()
    }

    fun refuse(id: Int) {
        post.tell(messageOf(id = id, file = missing))
    }

    fun onGone() {
        wanted.values.forEach { file ->
            val _ = file.claim()
            file.serving?.cancel()
        }
        wanted.clear()
    }

    private fun finish(id: Int, file: RemoteFile) {
        val _ = wanted.remove(id, file)
        if (file.claim()) refuse(id)
    }

    private fun messageOf(id: Int, file: ServedFile): RemoteMessage {
        val message = RemoteMessage(RemoteCommand.Served).number(id)
        val headers = file.headers.entries.joinToString("\r\n") { [name, value] -> "$name: $value" }
        val head = message.flag(file.isFound).text(headers)
        return head.bytes(file.bytes.toByteArray())
    }

    private fun pageOf(address: String): String = address.substringBefore('#')

    private companion object {
        const val WANTED: Int = 4_096
        const val PAGES: Int = 64
        val missing: ServedFile = ServedFile(resource = null, security = "default-src 'none'")
    }
}
