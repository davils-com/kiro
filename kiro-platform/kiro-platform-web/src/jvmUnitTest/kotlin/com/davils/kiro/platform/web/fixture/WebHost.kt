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

import com.sun.net.httpserver.HttpServer
import java.net.InetAddress
import java.net.InetSocketAddress
import java.util.concurrent.ConcurrentLinkedQueue

internal class WebHost(pages: Map<String, String>, headers: Map<String, String> = emptyMap()) : AutoCloseable {
    private val server = HttpServer.create(InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0)

    val asked: ConcurrentLinkedQueue<String> = ConcurrentLinkedQueue()

    val origin: String = "http://127.0.0.1:${server.address.port}"

    val start: String = "$origin/"

    init {
        server.createContext("/") { exchange ->
            val path = exchange.requestURI.path
            asked += path
            val page = pages[path]
            val target = page?.takeIf { text -> text.startsWith(TO) }
            val name = path.substringAfterLast('/')
            val disposition = """attachment; filename="$name"""".takeIf { name.endsWith(".zip") } ?: "inline"
            val status = MOVED.takeIf { target != null } ?: FOUND
            target?.let { text -> exchange.responseHeaders.add("Location", text.removePrefix(TO)) }
            exchange.responseHeaders.add("Content-Disposition", disposition)
            exchange.responseHeaders.add("Content-Type", "text/html;charset=utf-8")
            exchange.responseHeaders.add("Access-Control-Allow-Origin", "*")
            headers.forEach { [header, value] -> exchange.responseHeaders.add(header, value) }
            exchange.sendResponseHeaders(status.takeIf { page != null } ?: MISSING, 0L)
            exchange.responseBody.use { body -> body.write(page.orEmpty().toByteArray()) }
        }
        server.start()
    }

    override fun close() {
        server.stop(0)
    }

    companion object {
        const val TO: String = "to "

        private const val FOUND: Int = 200
        private const val MOVED: Int = 302
        private const val MISSING: Int = 404
    }
}
