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

package com.davils.kiro.platform.web.fixture

import com.davils.katalog.files.Disk
import com.davils.katalog.files.FilePath
import com.davils.katalog.files.PathStyle
import com.davils.katalog.files.deleteRecursively
import com.davils.kiro.platform.foreign.macos.Completions
import com.davils.kiro.platform.foreign.macos.ObjectiveC
import com.davils.kiro.platform.web.drive.internal.linux.LinuxProfiles
import com.davils.kiro.platform.web.drive.internal.macos.MainThread
import com.davils.kiro.platform.web.drive.internal.macos.WebKit
import com.davils.kiro.platform.web.drive.internal.macos.WebKitProfiles
import com.davils.kiro.platform.web.drive.internal.windows.WindowsProfiles
import com.davils.kiro.platform.web.policy.WebProfile
import com.davils.kore.core.annotation.DavilsInternal
import io.kotest.assertions.nondeterministic.eventually
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout

internal object StoredProfiles {
    private val own = WebProfile.Stored("kiro-test")

    suspend fun use(block: suspend (WebProfile.Stored) -> Unit) {
        try {
            block(own)
        } finally {
            withContext(NonCancellable) { eventually(patience) { forget() } }
        }
    }

    private suspend fun forget() {
        when (system) {
            "Mac" -> isRemoved() shouldBe true
            "Linux" -> erase(LinuxProfiles.folderOf(own), PathStyle.Posix)
            "Windows" -> erase(WindowsProfiles.folderOf(own), PathStyle.Windows)
        }
    }

    private suspend fun erase(folder: String, style: PathStyle, dispatcher: CoroutineDispatcher = Dispatchers.IO) {
        val _ = Disk(dispatcher).deleteRecursively(FilePath.parse(folder, style))
    }

    private suspend fun isRemoved(): Boolean {
        val ended = CompletableDeferred<Boolean>()
        MainThread.insist {
            val done = Completions.of { problem, _ -> val _ = ended.complete(ObjectiveC.isNil(problem)) }
            val stores = WebKit.type("WKWebsiteDataStore")
            val id = WebKit.id(WebKitProfiles.idOf(own))
            ObjectiveC.tell(stores, "removeDataStoreForIdentifier:completionHandler:", id, done)
        }
        return withTimeout(patience) { ended.await() }
    }
}
