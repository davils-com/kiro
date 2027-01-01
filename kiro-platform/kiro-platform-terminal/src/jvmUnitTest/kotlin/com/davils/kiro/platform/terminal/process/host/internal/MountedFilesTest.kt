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

package com.davils.kiro.platform.terminal.process.host.internal

import com.davils.katalog.core.fileSystem
import com.davils.kiro.platform.terminal.process.host.HostFacts
import com.davils.kiro.platform.terminal.process.host.TerminalSystem
import com.davils.kiro.platform.terminal.process.host.hostFacts
import io.kotest.core.spec.style.FunSpec
import io.kotest.engine.spec.tempdir
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldNotBeEmpty
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import java.io.File
import java.nio.file.Files

private const val KNOWN: String = "/etc/shells"

private const val ZSH: String = "/bin/zsh"

class MountedFilesTest : FunSpec({
    test("the disk is read, and never written") {
        val root = tempdir().canonicalFile
        File(root, "etc").mkdirs() shouldBe true
        File(root, "etc/shells").writeText("/bin/zsh\n")
        File(root, "bin").mkdirs() shouldBe true
        File(root, "bin/zsh").createNewFile() shouldBe true
        File(root, "bin/zsh").setExecutable(true) shouldBe true
        val _ = Files.createSymbolicLink(File(root, "usr").toPath(), File("bin").toPath())
        val _ = Files.createSymbolicLink(File(root, "bin/rzsh").toPath(), File("../bin/./zsh").toPath())
        val files = fileSystem(CoroutineScope(Job()))
        val host = MountedFiles(files = files, system = TerminalSystem.MacOs, root = root.path)
        host.text(KNOWN) shouldBe "/bin/zsh\n"
        host.text("/etc/none").shouldBeNull()
        host.isProgram(ZSH) shouldBe true
        host.isProgram(KNOWN) shouldBe false
        host.isProgram("/gone") shouldBe false
        host.isFolder("/etc") shouldBe true
        host.isFolder(KNOWN) shouldBe false
        host.isFile(KNOWN) shouldBe true
        host.isFile("/etc") shouldBe false
        host.realOf("/usr/rzsh") shouldBe ZSH
        host.realOf(ZSH) shouldBe ZSH
        files.mounts.shouldNotBeEmpty()
        host.close()
        files.mounts.shouldBeEmpty()
        files.close()
    }

    test("a place that cannot be read is empty") {
        val files = fileSystem(CoroutineScope(Job()))
        val host = MountedFiles(files = files, system = TerminalSystem.MacOs, root = "relative")
        host.text(KNOWN).shouldBeNull()
        host.isProgram(ZSH) shouldBe false
        host.isFolder("/") shouldBe false
        host.isFile("/") shouldBe false
        host.realOf(ZSH) shouldBe ZSH
        host.close()
        files.close()
    }

    test("the facts of this machine are known") {
        val facts = hostFacts()
        facts.home shouldBe System.getProperty("user.home")
        "$facts" shouldBe "HostFacts(${facts.system})"
        facts.isHere(facts.hostName) shouldBe true
    }

    test("the name of the computer is known with and without its domain") {
        val name = HostNames.of(TerminalSystem.Windows, mapOf("COMPUTERNAME" to "ADA"))
        val facts = HostFacts(
            system = TerminalSystem.Windows,
            environment = emptyMap(),
            home = "C:/",
            language = "en_US",
            hostName = name,
        )
        listOf(null, "", "localhost", "ada", "Ada.local").all(facts::isHere) shouldBe true
        facts.isHere("other") shouldBe false
        HostNames.of(TerminalSystem.Other, emptyMap()).shouldBeNull()
        val unknown = HostFacts(system = facts.system, environment = emptyMap(), home = "/", language = "")
        unknown.isHere("ada") shouldBe false
    }
})
