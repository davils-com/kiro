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

package com.davils.kiro.application.addon.shortcut

import com.davils.kaddon.core.addon.createAddon
import com.davils.kaddon.core.health.HealthStatus
import com.davils.katalog.directories.HostPath
import com.davils.katalog.files.Disk
import com.davils.katalog.files.DiskDirectory
import com.davils.katalog.files.DiskFile
import com.davils.katalog.files.create
import com.davils.katalog.files.delete
import com.davils.katalog.files.deleteRecursively
import com.davils.katalog.files.readText
import com.davils.katalog.files.realPath
import com.davils.katalog.files.walk
import com.davils.katalog.files.write
import com.davils.kiro.application.addon.config.Config
import com.davils.kiro.application.addon.filesystem.ChangeablePolicy
import com.davils.kiro.application.addon.filesystem.FileSystem
import com.davils.kiro.application.addon.filesystem.directories
import com.davils.kiro.application.addon.shortcut.action.ShortcutAction
import com.davils.kiro.application.addon.shortcut.config.ShortcutSettings
import com.davils.kiro.application.addon.shortcut.config.shortcuts
import com.davils.kiro.application.addon.shortcut.dispatch.internal.ActionRun
import com.davils.kiro.application.addon.shortcut.fixture.Editor
import com.davils.kiro.application.addon.shortcut.fixture.Logged
import com.davils.kiro.application.addon.shortcut.fixture.SlowStore
import com.davils.kiro.application.addon.shortcut.fixture.actionOf
import com.davils.kiro.application.addon.shortcut.fixture.keys
import com.davils.kiro.application.addon.shortcut.fixture.scoped
import com.davils.kiro.application.addon.shortcut.keymap.BindingSource
import com.davils.kiro.application.addon.shortcut.keymap.FindingKind
import com.davils.kiro.application.addon.shortcut.keymap.Keymap
import com.davils.kiro.application.addon.shortcut.keymap.RebindResult
import com.davils.kiro.application.addon.shortcut.keymap.impl
import com.davils.kiro.application.addon.shortcut.keymap.reset
import com.davils.kiro.application.core.Application
import com.davils.kiro.application.core.ApplicationBuilder
import com.davils.kiro.application.core.logging.ApplicationLoggings
import com.davils.kiro.application.testing.testApplication
import com.davils.kore.core.outcome.failureOrNull
import io.kotest.assertions.nondeterministic.eventually
import io.kotest.core.TestConfiguration
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.single
import kotlin.time.Duration.Companion.seconds
import kotlin.uuid.Uuid

private const val SECRET: String = "hunter2"

private const val TEXT: String = "shortcuts.yaml"

private const val SAVE: String = "save"

private const val SAVE_KEYS: String = "Primary+S"

private const val FREE: String = "F2"

private val save: ShortcutAction = actionOf(SAVE, SAVE_KEYS)

private val search: ShortcutAction = actionOf("search", "Primary+F")

private val Application.keymap: Keymap get() = checkNotNull(host.addons.find(Shortcuts))

private fun diskOn(dispatcher: CoroutineDispatcher = Dispatchers.IO): Disk = Disk(dispatcher)

private val disk: Disk = diskOn()

private suspend fun TestConfiguration.folder(): DiskDirectory {
    val folder = disk.temp.directory("kiro-${Uuid.random()}")
    folder.create { ownerOnly() }
    afterSpec { val _ = folder.deleteRecursively() }
    return folder
}

private suspend fun DiskDirectory.host(): HostPath = HostPath.parse("${realPath()}")

private suspend fun described(
    scope: CoroutineScope,
    logged: Logged,
    root: DiskDirectory,
    shared: DiskDirectory? = null,
    more: ApplicationBuilder.() -> Unit = {},
): Application {
    val place = root.host()
    val enforced = shared?.host()
    return testApplication(scope) {
        kaddon {
            val recording = createAddon(id = "com.acme.logging") {
                extend(ApplicationLoggings, logged)
                start { logged }
            }
            install(recording)
            install(Shortcuts) { actions(save, search) }
            install(FileSystem) {
                changeablePolicy = ChangeablePolicy.Warn
                directories(shared = enforced) { portableRoot = place }
            }
            install(Config) { shortcuts() }
        }
        more()
    }
}

private suspend fun Application.started(): Application {
    start().failureOrNull() shouldBe null
    return this
}

private suspend fun DiskDirectory.text(): DiskFile {
    val folder = walk { include("**/config") }.single()
    return disk.file(folder.path.resolve(TEXT))
}

private val Application.kinds: List<FindingKind>
    get() {
        val findings = keymap.findings.value
        return findings.map { finding -> finding.kind }
    }

private suspend fun prepared(scope: CoroutineScope, root: DiskDirectory, text: String): DiskFile {
    val preparing = described(scope, Logged(), root)
    val _ = preparing.started().stop()
    val file = root.text()
    file.write(text)
    return file
}

class ShortcutsTest : FunSpec({
    context("the text of the user") {
        test("keeps a changed binding for the next start") {
            val root = folder()
            scoped { scope ->
                val first = described(scope, Logged(), root).started()
                first.keymap.rebind(save, listOf(keys(FREE), keys("Primary+K S"))) shouldBe RebindResult.Applied
                val _ = first.stop()
                root.text().readText() shouldContain SAVE
                val second = described(scope, Logged(), root).started()
                second.keymap.bindingsOf(save) shouldBe listOf(keys(FREE), keys("Primary+K S"))
                second.keymap.reset(save) shouldBe RebindResult.Applied
                second.keymap.bindingsOf(save) shouldBe listOf(keys(SAVE_KEYS))
                val _ = second.stop()
            }
        }

        test("applies while the application runs, and its conflict is told once, in every way") {
            val root = folder()
            scoped { scope ->
                val file = prepared(scope, root, "bindings: {}")
                val logged = Logged()
                val application = described(scope, logged, root).started()
                application.host.health().status shouldBe HealthStatus.Up
                file.write("bindings:\n  save: [F2]\n  search: [F2]")
                eventually(20.seconds) { logged.conflicts shouldHaveSize 2 }
                application.keymap.bindingsOf(save).shouldBeEmpty()
                application.kinds.distinct() shouldBe listOf(FindingKind.Ambiguous)
                application.host.health().status shouldBe HealthStatus.Degraded
                logged.conflicts.first() shouldContain "binding=\"F2\""
                logged.conflicts.first() shouldContain "source=\"Changed\""
                file.write("bindings:\n  save: [F2]")
                eventually(20.seconds) { logged.count("The shortcuts have no conflict any more") shouldBe 1 }
                application.keymap.bindingsOf(save) shouldBe listOf(keys(FREE))
                application.host.health().status shouldBe HealthStatus.Up
                logged.conflicts shouldHaveSize 2
                val _ = application.stop()
            }
        }

        test("leaves the defaults when it is broken, and is kept as it is") {
            val root = folder()
            scoped { scope ->
                listOf("bindings: [\n", "sequenceTimeoutMillis: -1", "other: 1").forEach { text ->
                    val file = prepared(scope, root, text)
                    val application = described(scope, Logged(), root).started()
                    application.keymap.bindingsOf(save) shouldBe listOf(keys(SAVE_KEYS))
                    application.host.health().status shouldBe HealthStatus.Degraded
                    application.keymap.rebind(save, listOf(keys(FREE))) shouldBe RebindResult.NotStored
                    val _ = application.stop()
                    file.readText() shouldBe text
                    file.delete()
                }
            }
        }

        test("loses only the binding that cannot be read, whose text never reaches the log") {
            val root = folder()
            scoped { scope ->
                val _ = prepared(scope, root, "bindings:\n  save: [hunter2, F2]\n  gone: [F3]")
                val logged = Logged()
                val application = described(scope, logged, root).started()
                application.keymap.bindingsOf(save) shouldBe listOf(keys(FREE))
                eventually(5.seconds) { logged.count("A shortcut needs attention") shouldBe 2 }
                logged.logger.records.joinToString { record -> "${record.message} ${record.fields}" } shouldNotContain
                    SECRET
                val _ = application.stop()
            }
        }
    }

    context("the policy of an administrator") {
        suspend fun enforced(text: String, block: suspend (CoroutineScope, DiskDirectory) -> Unit) {
            val shared = folder().directory("studio")
            val policy = shared.directory("policy")
            policy.file(TEXT).write(text) { createParents() }
            scoped { scope -> block(scope, shared) }
        }

        test("wins over the user and cannot be changed") {
            enforced("bindings:\n  save: [F9]") { scope, shared ->
                val root = folder()
                val application = described(scope = scope, logged = Logged(), root = root, shared = shared).started()
                application.keymap.bindingsOf(save) shouldBe listOf(keys("F9"))
                application.keymap.sourceOf(save) shouldBe BindingSource.Enforced
                application.keymap.rebind(save, listOf(keys(FREE))) shouldBe RebindResult.Enforced
                application.keymap.reset(save) shouldBe RebindResult.Enforced
                application.keymap.rebind(search, listOf(keys(FREE))) shouldBe RebindResult.Applied
                val _ = application.stop()
            }
        }

        test("holds on when the addon of the settings goes away") {
            enforced("bindings:\n  save: [F9]") { scope, shared ->
                val root = folder()
                val application = described(scope = scope, logged = Logged(), root = root, shared = shared).started()
                application.host.unload(Config.id).failureOrNull() shouldBe null
                eventually(5.seconds) { application.host.addons.find(Config) shouldBe null }

                application.keymap.rebind(save, listOf(keys(FREE))) shouldBe RebindResult.Enforced
                application.keymap.bindingsOf(save) shouldBe listOf(keys("F9"))
                val _ = application.stop()
            }
        }

        test("refuses the start when a binding in it cannot be read") {
            enforced("bindings:\n  save: [Hyper+X]") { scope, shared ->
                val application = described(scope = scope, logged = Logged(), root = folder(), shared = shared)
                application.start().failureOrNull() shouldNotBe null
                val _ = application.stop()
            }
        }
    }

    test("what the keys start is told by its id, with a denial, a failure and a handler in the wrong place") {
        scoped { scope ->
            val logged = Logged()
            val application = described(scope, logged, folder()).started()
            val runner = application.keymap.impl.runner
            val denied = actionOf("denied", "F5") { roles("operator") }
            runner.run(run = ActionRun(action = search, owner = search) {}, scope = scope)
            runner.run(run = ActionRun(action = denied, owner = denied) {}, scope = scope)
            runner.run(run = ActionRun(action = save, owner = save) { error(SECRET) }, scope = scope)
            runner.observer.misplaced(actionOf("inner", "F6", context = Editor))
            eventually(5.seconds) {
                logged.count("A shortcut started an action") shouldBe 2
                logged.count("A shortcut was denied, because the principal lacks a role") shouldBe 1
                logged.count("A shortcut is handled outside of its context and never starts") shouldBe 1
                logged.count("Code of the application failed and was contained") shouldBe 1
            }
            logged.logger.records.joinToString { record -> "${record.message} ${record.fields}" } shouldNotContain
                SECRET
            val _ = application.stop()
        }
    }

    test("bindings that are read early and told late do not replace newer ones") {
        scoped { scope ->
            val store = SlowStore()
            val slow = createAddon(id = "com.acme.slow") {
                extend(ShortcutStores, store)
                start { store }
            }
            val application = testApplication(scope) {
                kaddon {
                    install(slow)
                    install(Shortcuts) { actions(save, search) }
                }
            }
            application.started().keymap.rebind(save, listOf(keys(FREE))) shouldBe RebindResult.Applied
            store.deliver()
            application.keymap.bindingsOf(save) shouldBe listOf(keys(FREE))
            val _ = application.stop()
        }
    }

    test("another addon contributes an action while the application runs, with what it does") {
        scoped { scope ->
            val logged = Logged()
            val application = described(scope, logged, folder()).started()
            val late = actionOf("late", "F7")
            val addon = createAddon(id = "com.acme.late") {
                extend(ShortcutHandlings, shortcutHandling(late) {})
                start { late }
            }
            val _ = application.host.load(addon)
            eventually(5.seconds) { application.keymap.bindingsOf(late) shouldBe listOf(keys("F7")) }
            val _ = application.stop()
        }
    }

    test("the settings show counts and compare what they hold") {
        val settings = ShortcutSettings(bindings = mapOf(SAVE to listOf(FREE)))
        settings shouldBe ShortcutSettings(bindings = mapOf(SAVE to listOf(FREE)))
        settings.hashCode() shouldBe ShortcutSettings(bindings = mapOf(SAVE to listOf(FREE))).hashCode()
        "$settings" shouldBe "ShortcutSettings(bindings=1, sequenceTimeoutMillis=1500)"
    }
})
