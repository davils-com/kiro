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

package com.davils.kiro.application.addon.autostart.internal

import com.davils.katalog.files.PathStyle
import com.davils.katalog.files.create
import com.davils.katalog.files.withTempDirectory
import com.davils.katalog.files.write
import com.davils.kiro.application.addon.autostart.AutostartFailure
import com.davils.kiro.application.addon.autostart.fixture.disk
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe

private const val PLANT: String = "plant"

private const val DOWNLOADS: String = "Downloads"

class DiskInspectionTest : FunSpec({
    test("a file or a bundle outside the untrusted places is trusted, everything else is not") {
        val disk = disk()
        disk.withTempDirectory(prefix = "kiro") { directory ->
            val bin = directory.directory("bin")
            bin.create()
            val launcher = bin.file(PLANT)
            launcher.write(PLANT)
            val bundle = bin.directory("Plant.app")
            bundle.create()
            val folder = bin.directory("plain")
            folder.create()
            val downloads = directory.directory(DOWNLOADS)
            downloads.create()
            val downloaded = downloads.file(PLANT)
            downloaded.write(PLANT)
            val inspection = DiskInspection(disk) { _ -> listOf(downloads.path) }
            inspection.failureOf("${launcher.path}") shouldBe null
            inspection.failureOf("${bundle.path}") shouldBe null
            inspection.failureOf("${downloaded.path}") shouldBe AutostartFailure.UntrustedLauncher
            inspection.failureOf("${folder.path}") shouldBe AutostartFailure.InvalidLauncher
            inspection.failureOf("${bin.path}${disk.style.separator}missing") shouldBe AutostartFailure.MissingLauncher
            inspection.failureOf("relative") shouldBe AutostartFailure.InvalidLauncher
            "$inspection" shouldBe "DiskInspection"
        }
    }

    test("a link from a trusted place into the downloads is followed and refused").config(
        enabled = disk().style == PathStyle.Posix,
    ) {
        val disk = disk()
        disk.withTempDirectory(prefix = "kiro") { directory ->
            val downloads = directory.directory(DOWNLOADS)
            downloads.create()
            val downloaded = downloads.file(PLANT)
            downloaded.write(PLANT)
            val link = directory.link(PLANT)
            val _ = link.create(downloaded.path)
            val inspection = DiskInspection(disk) { _ -> listOf(downloads.path) }
            inspection.failureOf("${link.path}") shouldBe AutostartFailure.UntrustedLauncher
        }
    }

    test("the downloads of a desktop in another language are read from its list of directories") {
        val home = disk().home.path
        val desktop = $$"""XDG_DESKTOP_DIR="$HOME/Bureau""""
        val downloads = $$"""XDG_DOWNLOAD_DIR="$HOME/Réception""""
        val text = listOf("# comment", desktop, downloads).joinToString(separator = "\n")
        DiskInspection.downloadsOf(text = text, home = home) shouldBe home.resolve("Réception")
        DiskInspection.downloadsOf(text = $$"""XDG_DOWNLOAD_DIR="$HOME"""", home = home) shouldBe null
        DiskInspection.downloadsOf(text = """XDG_DOWNLOAD_DIR="Downloads"""", home = home) shouldBe null
        DiskInspection.downloadsOf(text = "", home = home) shouldBe null
    }

    test("the temporary directory and the downloads of the user are untrusted by default") {
        val disk = disk()
        DiskInspection.untrustedOf(disk) shouldContain disk.temp.path
        DiskInspection.untrustedOf(disk) shouldContain disk.home.path.resolve(DOWNLOADS)
        disk.withTempDirectory(prefix = "kiro") { directory ->
            val launcher = directory.file(PLANT)
            launcher.write(PLANT)
            DiskInspection(disk).failureOf("${launcher.path}") shouldBe AutostartFailure.UntrustedLauncher
        }
    }
})
