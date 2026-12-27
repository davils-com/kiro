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

@file:OptIn(DavilsInternal::class)

package com.davils.kiro.platform.web.drive.internal.macos

import com.davils.kiro.platform.foreign.macos.ObjectiveC
import com.davils.kiro.platform.web.drive.internal.DriverHost
import com.davils.kiro.platform.web.drive.internal.ServedFile
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.annotation.DavilsPlatformBinding
import com.davils.kore.core.failure.attempted
import com.davils.kore.core.failure.isolated
import kotlinx.coroutines.launch
import java.lang.foreign.Arena
import java.lang.foreign.MemorySegment

@DavilsPlatformBinding
internal class WebKitTasks(private val host: DriverHost) {
    private val running = mutableMapOf<Long, WebKitTask>()

    fun start(task: MemorySegment) {
        val address = WebKit.addressOf(ObjectiveC.ask(task, "request"))
        val wanted = WebKitTask(task = ObjectiveC.ask(task, "retain"), address = address)
        running[task.address()] = wanted
        if (running.size > PARALLEL) return refuse(wanted)
        wanted.serving = host.scope.launch {
            val served = attempted {
                host.serve(address) { file -> MainThread.run { answer(wanted = wanted, file = file) } }
            }
            if (served.isFailure) MainThread.insist { refuse(wanted) }
        }
    }

    fun stop(task: MemorySegment) {
        running.remove(task.address())?.let(::drop)
    }

    fun close() {
        val left = running.values.toList()
        running.clear()
        left.forEach { wanted -> val _ = isolated { drop(wanted) } }
    }

    private fun answer(wanted: WebKitTask, file: ServedFile) {
        if (!isRunning(wanted)) return
        val response = responseOf(address = wanted.address, file = file)
        val content = dataOf(file.bytes.toByteArray())
        ObjectiveC.tell(wanted.task, "didReceiveResponse:", response)
        ObjectiveC.tell(wanted.task, "didReceiveData:", content)
        ObjectiveC.tell(wanted.task, "didFinish")
        finish(wanted)
    }

    private fun refuse(wanted: WebKitTask) {
        if (!isRunning(wanted)) return
        try {
            ObjectiveC.tell(wanted.task, "didFailWithError:", failureOf())
        } finally {
            finish(wanted)
        }
    }

    private fun failureOf(): MemorySegment = ObjectiveC.ask(
        WebKit.type("NSError"),
        "errorWithDomain:code:userInfo:",
        ObjectiveC.string("NSURLErrorDomain"),
        NOT_LOADED,
        MemorySegment.NULL,
    )

    private fun isRunning(wanted: WebKitTask): Boolean = running[wanted.task.address()] === wanted

    private fun finish(wanted: WebKitTask) {
        val _ = running.remove(wanted.task.address())
        ObjectiveC.release(wanted.task)
    }

    private fun drop(wanted: WebKitTask) {
        wanted.serving?.cancel()
        ObjectiveC.release(wanted.task)
    }

    private fun responseOf(address: String, file: ServedFile): MemorySegment {
        val headers = ObjectiveC.ask(WebKit.type("NSMutableDictionary"), "dictionary")
        val fields = file.headers + ("Content-Length" to file.bytes.size.toString())
        fields.forEach { [name, value] ->
            ObjectiveC.tell(headers, "setObject:forKey:", ObjectiveC.string(value), ObjectiveC.string(name))
        }
        val response = ObjectiveC.ask(
            ObjectiveC.ask(WebKit.type("NSHTTPURLResponse"), "alloc"),
            "initWithURL:statusCode:HTTPVersion:headerFields:",
            WebKit.url(address),
            FOUND.takeIf { file.isFound } ?: MISSING,
            ObjectiveC.string("HTTP/1.1"),
            headers,
        )
        return ObjectiveC.autoreleased(response)
    }

    private fun dataOf(bytes: ByteArray): MemorySegment = Arena.ofConfined().use { arena ->
        val copy = arena.allocate(bytes.size.toLong()).copyFrom(MemorySegment.ofArray(bytes))
        ObjectiveC.ask(WebKit.type("NSData"), "dataWithBytes:length:", copy, bytes.size.toLong())
    }

    private companion object {
        const val FOUND: Long = 200
        const val MISSING: Long = 404
        const val NOT_LOADED: Long = -1_000
        const val PARALLEL: Int = 1_024
    }
}
