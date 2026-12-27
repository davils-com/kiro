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

import com.davils.kiro.platform.foreign.macos.Completions
import com.davils.kiro.platform.foreign.macos.ObjectiveC
import com.davils.kiro.platform.web.drive.internal.ContentFilter
import com.davils.kiro.platform.web.drive.internal.Handover
import com.davils.kiro.platform.web.policy.WebPolicy
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.annotation.DavilsPlatformBinding
import com.davils.kore.core.failure.isolated
import java.lang.foreign.MemorySegment
import java.util.UUID

@DavilsPlatformBinding
internal object WebKitFilters {
    suspend fun of(policy: WebPolicy): MemorySegment {
        val filter = ContentFilter.of(policy)
        val name = "kiro-${UUID.nameUUIDFromBytes(filter.toByteArray())}"
        val compiled = Handover(::release)
        MainThread.insist {
            val started = isolated { compile(name = name, filter = filter, compiled = compiled) }
            started.exceptionOrNull()?.let(compiled::fail)
        }
        val list = compiled.take(MainThread.patience)
        check(!ObjectiveC.isNil(list)) { "WebKit did not take the rules of the policy" }
        return list
    }

    private fun compile(name: String, filter: String, compiled: Handover<MemorySegment>) {
        val done = Completions.of { list, _ ->
            compiled.give(ObjectiveC.ask(list, "retain"))
            erase(name)
        }
        ObjectiveC.tell(
            store(),
            "compileContentRuleListForIdentifier:encodedContentRuleList:completionHandler:",
            ObjectiveC.string(name),
            ObjectiveC.string(filter),
            done,
        )
    }

    fun release(filter: MemorySegment) {
        MainThread.insist { ObjectiveC.release(filter) }
    }

    fun store(): MemorySegment = ObjectiveC.ask(WebKit.type("WKContentRuleListStore"), "defaultStore")

    private fun erase(name: String) {
        val ended = Completions.of { _, _ -> }
        val message = "removeContentRuleListForIdentifier:completionHandler:"
        ObjectiveC.tell(store(), message, ObjectiveC.string(name), ended)
    }
}
