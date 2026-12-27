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

package com.davils.kiro.platform.web.drive.internal

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe

private const val HOME: String = "/home/me"
private const val MAIN: String = "MainKt"
private const val JAR: String = "app.jar"
private const val JARS: String = "a.jar:b.jar"
private const val INSTALLED: String = "/opt/My Plant/app.jar"
private const val PLANT: String = "/opt/My Plant"

private fun started(command: String?, path: String? = null, folder: String? = HOME): Map<String, String?> =
    mapOf("sun.java.command" to command, "java.class.path" to path, "user.dir" to folder)

private fun identityOf(properties: Map<String, String?>, place: String? = null): String? =
    ApplicationIdentity.current(properties::get) { name -> place.takeIf { name == MAIN } }

private fun jarIn(path: String, folder: String = HOME, arguments: String = ""): String? =
    identityOf(started(command = path + arguments, path = path, folder = folder))

class ApplicationIdentityTest : FunSpec({
    test("an installed application is known by its program") {
        val installed = started(command = "Main --quiet", path = JAR) + ("jpackage.app-path" to "/a")
        identityOf(installed) shouldBe ApplicationIdentity.of("/a")
    }

    test("two programs in different places are two applications") {
        val jars = listOf(
            jarIn("/opt/My Plant/viewer.jar"),
            jarIn("/opt/My Viewer/viewer.jar"),
            jarIn(path = JAR, folder = "/opt/a"),
            jarIn(path = JAR, folder = "/opt/b"),
            jarIn("""C:\Program Files\A\a.jar"""),
            jarIn("""C:\Program Files\B\b.jar"""),
        )
        val classes = listOf("file:/opt/a/lib/a.jar", "file:/opt/b/lib/a.jar").map { place ->
            identityOf(started(command = MAIN, path = "lib/a.jar"), place = place)
        }
        (jars + classes).filterNotNull().toSet() shouldHaveSize jars.size + classes.size
    }

    test("an application stays the same however it is started") {
        val known = jarIn(INSTALLED).shouldNotBeNull()
        jarIn(path = INSTALLED, arguments = " --open a b") shouldBe known
        jarIn(path = JAR, folder = PLANT) shouldBe known
        jarIn(path = "../My Plant/./app.jar", folder = "/opt/other") shouldBe known
        val place = "file:/opt/a.jar"
        val direct = identityOf(started(command = MAIN, path = JARS), place = place).shouldNotBeNull()
        identityOf(started(command = "$MAIN --open a", path = "a.jar:c.jar"), place = place) shouldBe direct
        identityOf(started(command = "plant.app/$MAIN", path = ""), place = place) shouldBe direct
    }

    test("a program whose class nobody finds is known by all it was started with") {
        val hidden = identityOf(started(command = null, path = JARS)).shouldNotBeNull()
        identityOf(started(command = null, path = JARS)) shouldBe hidden
        (identityOf(started(command = null, path = "a.jar")) == hidden) shouldBe false
    }

    test("a program that nothing tells apart has no identity") {
        identityOf(started(command = null)).shouldBeNull()
        identityOf(started(MAIN)).shouldBeNull()
        jarIn(path = JAR, folder = "").shouldBeNull()
    }

    test("this program knows where its class lies") {
        ApplicationIdentity.current().shouldNotBeNull() shouldBe ApplicationIdentity.current()
    }
})
