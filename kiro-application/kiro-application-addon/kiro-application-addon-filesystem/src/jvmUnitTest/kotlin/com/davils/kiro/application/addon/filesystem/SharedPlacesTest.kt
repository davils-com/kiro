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

package com.davils.kiro.application.addon.filesystem

import com.davils.katalog.core.file.FileFailure
import com.davils.katalog.core.file.FileResult
import com.davils.katalog.core.file.getOrNull
import com.davils.katalog.core.file.getOrThrow
import com.davils.katalog.core.fileSystem
import com.davils.katalog.core.path.Path
import com.davils.katalog.core.path.RelativePath
import com.davils.katalog.core.provider.ProviderResult
import com.davils.katalog.core.readText
import com.davils.katalog.directories.HostPath
import com.davils.katalog.files.DiskDirectory
import com.davils.katalog.files.info
import com.davils.katalog.files.write
import com.davils.katalog.local.LocalProvider
import com.davils.katalog.local.localProvider
import com.davils.kiro.application.addon.filesystem.fixture.TEXT
import com.davils.kiro.application.addon.filesystem.fixture.administratorsOf
import com.davils.kiro.application.addon.filesystem.fixture.allowWriting
import com.davils.kiro.application.addon.filesystem.fixture.enforcing
import com.davils.kiro.application.addon.filesystem.fixture.folder
import com.davils.kiro.application.addon.filesystem.fixture.forbidWriting
import com.davils.kiro.application.addon.filesystem.fixture.host
import com.davils.kiro.application.addon.filesystem.fixture.protect
import com.davils.kiro.application.addon.filesystem.fixture.scoped
import com.davils.kiro.application.addon.filesystem.fixture.unprotect
import com.davils.kiro.application.addon.filesystem.internal.GuardedProvider
import com.davils.kiro.application.addon.filesystem.internal.PolicyState
import com.davils.kiro.application.addon.filesystem.internal.SharedDirectory
import com.davils.kiro.application.addon.filesystem.internal.SharedPlaces
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds
import com.davils.katalog.core.FileSystem as KatalogFileSystem

private const val SERVER: String = "server.yaml"

private const val NEXT: String = "port: 2"

private val Enforced: Path = Path.parse("policy://server.yaml")

private val Root: Path = Path.parse("policy://")

private val Refused: ChangeablePolicy = ChangeablePolicy.Refuse

private val PATIENCE: Duration = 10.seconds

private suspend fun placesOf(shared: DiskDirectory, dispatcher: CoroutineDispatcher = Dispatchers.IO): SharedPlaces =
    SharedPlaces(root = shared.host(), administrators = administratorsOf(shared), dispatcher = dispatcher)

private fun localOf(place: HostPath, dispatcher: CoroutineDispatcher = Dispatchers.IO): () -> LocalProvider = {
    localProvider {
        root = place
        context = dispatcher
    }
}

private suspend fun <T> mounted(places: SharedPlaces, block: suspend (CoroutineScope, KatalogFileSystem) -> T): T =
    scoped { scope ->
        val files = fileSystem(scope) { places.mount(this) }
        try {
            block(scope, files)
        } finally {
            withContext(NonCancellable) { files.close() }
        }
    }

private suspend fun DiskDirectory.exchange(text: String) {
    val policy = directory(SharedDirectory.POLICY)
    allowWriting()
    policy.allowWriting()
    val _ = policy.moveTo(directory("former-$text".replace(oldValue = ": ", newValue = "-")))
    policy.file(SERVER).write(text) { createParents() }
    policy.protect()
    forbidWriting()
}

class SharedPlacesTest : FunSpec({
    test("a policy directory that is exchanged for another one is taken up in the next round") {
        val shared = enforcing(folder())
        val places = placesOf(shared)
        shared.protect()
        mounted(places) { scope, files ->
            places.inspect(Refused) shouldBe PolicyState.Sound
            files.readText(Enforced).getOrNull() shouldBe TEXT
            val batches = files.watch(Root).getOrThrow()
            val changed = scope.async(start = CoroutineStart.UNDISPATCHED) {
                batches.first { batch -> batch.events.any { event -> event.path == Enforced } }
            }
            shared.exchange(NEXT)
            places.inspect(Refused) shouldBe PolicyState.Sound
            files.readText(Enforced).getOrNull() shouldBe NEXT
            val batch = withTimeout(PATIENCE) { changed.await() }
            batch.events.map { event -> event.path } shouldContain Enforced
        }
        shared.unprotect()
    }

    test("a link to the policy that leads elsewhere is followed in the next round") {
        val shared = enforcing(folder())
        val policy = shared.directory(SharedDirectory.POLICY)
        val place = folder()
        val first = policy.moveTo(place.directory("first"))
        val second = place.directory("second")
        second.file(SERVER).write(NEXT) { createParents() }
        val link = shared.link(SharedDirectory.POLICY)
        link.create(first.path)
        listOf(first, second).forEach { target -> target.protect() }
        shared.forbidWriting()
        val places = placesOf(shared)
        mounted(places) { _, files ->
            places.inspect(Refused) shouldBe PolicyState.Sound
            files.readText(Enforced).getOrNull() shouldBe TEXT
            shared.allowWriting()
            link.create(second.path, overwrite = true)
            shared.forbidWriting()
            places.inspect(Refused) shouldBe PolicyState.Sound
            files.readText(Enforced).getOrNull() shouldBe NEXT
        }
        shared.allowWriting()
        listOf(first, second).forEach { target -> target.unprotect() }
    }

    test("a directory that is exchanged while it is opened is not taken up before the next round") {
        val places = listOf(folder(), folder())
        val keys = places.map { place -> checkNotNull(place.info().key) }
        val found = MutableStateFlow(keys.last())
        val opened = localOf(places.first().host())
        val provider = GuardedProvider(identity = { found.value }, open = opened)
        provider.settle(keys.first()) shouldBe false
        provider.list(RelativePath.EMPTY) shouldBe ProviderResult.Failure(FileFailure.NotFound)
        found.value = keys.first()
        provider.settle(keys.first()) shouldBe true
        provider.list(RelativePath.EMPTY) shouldBe ProviderResult.Success(emptyList())
        provider.close()
    }

    test("a policy that appears is applied unless the user can change it") {
        val shared = folder()
        val places = placesOf(shared)
        mounted(places) { _, files ->
            places.inspect(Refused) shouldBe PolicyState.Sound
            shared.file("policy/server.yaml").write(TEXT) { createParents() }
            places.inspect(Refused) shouldBe PolicyState.Changeable
            files.readText(Enforced) shouldBe FileResult.Failure(Enforced, FileFailure.NotFound)
            shared.protect()
            places.inspect(Refused) shouldBe PolicyState.Sound
            files.readText(Enforced).getOrNull() shouldBe TEXT
        }
        shared.unprotect()
    }

    test("a policy in force is withheld, not taken away, once the user can change it or it is gone for a moment") {
        val shared = enforcing(folder())
        val places = placesOf(shared)
        shared.protect()
        mounted(places) { _, files ->
            val withheld = FileFailure.Unavailable("withheld")
            places.inspect(Refused) shouldBe PolicyState.Sound
            shared.unprotect()
            places.inspect(Refused) shouldBe PolicyState.Changeable
            files.readText(Enforced) shouldBe FileResult.Failure(Enforced, withheld)
            files.list(Root) shouldBe FileResult.Failure(Root, withheld)
            shared.protect()
            places.inspect(Refused) shouldBe PolicyState.Sound
            files.readText(Enforced).getOrNull() shouldBe TEXT
            shared.unprotect()
            val _ = shared.directory(SharedDirectory.POLICY).moveTo(shared.directory("former"))
            places.inspect(Refused) shouldBe PolicyState.Sound
            files.readText(Enforced) shouldBe FileResult.Failure(Enforced, withheld)
            places.inspect(Refused) shouldBe PolicyState.Sound
            files.readText(Enforced) shouldBe FileResult.Failure(Enforced, FileFailure.NotFound)
        }
    }
})
