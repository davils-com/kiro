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

package com.davils.kiro.application.addon.autostart.internal

import com.davils.katalog.core.fileSystem
import com.davils.katalog.core.path.Scheme
import com.davils.katalog.directories.HostPath
import com.davils.katalog.files.FilePath
import com.davils.katalog.files.PathStyle
import com.davils.katalog.files.create
import com.davils.katalog.files.exists
import com.davils.katalog.files.readText
import com.davils.katalog.files.withTempDirectory
import com.davils.katalog.files.write
import com.davils.katalog.local.local
import com.davils.kiro.application.addon.autostart.fixture.disk
import com.davils.kiro.application.addon.autostart.fixture.scoped
import com.davils.kiro.platform.foreign.macos.FakeLoginItems
import com.davils.kore.core.annotation.DavilsInternal
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain

private const val TRUE: String = "true"

private val isAllowed: Boolean = System.getenv("KIRO_SYSTEM_TESTS") == TRUE || System.getenv("GITHUB_ACTIONS") == TRUE

private val isMacos: Boolean = System.getProperty("os.name").startsWith("Mac")

class RealSystemTest : FunSpec({
    test("macOS takes a launch agent written into a temporary mount, never a real login item")
        .config(enabled = isAllowed && isMacos) {
            scoped { scope ->
                val disk = disk()
                disk.withTempDirectory(prefix = "kiro") { directory ->
                    val agents = directory.directory("LaunchAgents")
                    agents.create()
                    val bin = directory.directory("bin")
                    bin.create()
                    val launcher = bin.file("plant")
                    launcher.write("plant")
                    val root = checkNotNull(HostPath.parseOrNull("${agents.path}", PathStyle.Posix))
                    val files = fileSystem(scope) {
                        mount(Scheme.of("autostart")) {
                            local {
                                this.root = root
                                isOwnerOnly = true
                            }
                        }
                    }
                    val platform = MacosPlatform(
                        items = FakeLoginItems(bundlePath = null),
                        inspection = DiskInspection(disk) { _ -> emptyList<FilePath>() },
                    )
                    val placement = Placement(
                        files = files,
                        appId = "com.davils.kiro.test",
                        name = "Kiro",
                        launcher = "${launcher.path}",
                        reason = null,
                    )
                    val entry = platform.entryOf(placement)
                    platform.inspection.failureOf("${launcher.path}") shouldBe null
                    entry.write() shouldBe Reading.Ours
                    entry.read() shouldBe Reading.Ours
                    agents.file("com.davils.kiro.test.plist").readText() shouldContain "<key>RunAtLoad</key>"
                    entry.remove() shouldBe Reading.Absent
                    agents.file("com.davils.kiro.test.plist").exists() shouldBe false
                    files.close()
                }
            }
        }
})
