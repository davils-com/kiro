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

package com.davils.kiro.platform.foreign.dbus

import com.davils.katalog.files.FilePath
import com.davils.katalog.files.PathStyle
import com.davils.kore.core.annotation.DavilsInternal
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val SYSTEM: String = "DBUS_SYSTEM_BUS_ADDRESS"

private const val SYSTEM_SOCKET: String = "/run/dbus/system_bus_socket"

private fun posix(text: String): FilePath = FilePath.parse(text, PathStyle.Posix)

private fun pathOf(address: String?, runtime: String? = null): FilePath? {
    val variables = mapOf("DBUS_SESSION_BUS_ADDRESS" to address, "XDG_RUNTIME_DIR" to runtime)
    return DbusAddress.of(variables::get)
}

class DbusAddressTest : FunSpec({
    context("the address of the bus") {
        test("is the first path it names") {
            pathOf("unix:path=/run/user/1000/bus,guid=1") shouldBe posix("/run/user/1000/bus")
            pathOf("tcp:host=a;unix:abstract=/tmp/x;unix:path=/b") shouldBe posix("/b")
            pathOf("unix:path=/tmp/a%20%c3%a4b") shouldBe posix("/tmp/a äb")
        }

        test("is the one of the session when none is set") {
            pathOf(address = null, runtime = "/run/user/1000") shouldBe posix("/run/user/1000/bus")
            pathOf(address = "", runtime = "") shouldBe null
        }

        test("is unknown when the bus has no path or a broken one") {
            pathOf(address = "unix:abstract=/tmp/x", runtime = "/run/user/1000") shouldBe null
            pathOf("unix:path=/tmp/%zz") shouldBe null
            pathOf("unix:path=/tmp/%00") shouldBe null
        }
    }

    context("the address of the system bus") {
        test("is the path it names, or the socket of the system when none is set") {
            val named = mapOf(SYSTEM to "unix:path=/var/run/dbus/socket")
            val blank = mapOf(SYSTEM to " ")
            val abstract = mapOf(SYSTEM to "unix:abstract=/tmp/x")

            DbusAddress.system(named::get) shouldBe posix("/var/run/dbus/socket")
            DbusAddress.system { null } shouldBe posix(SYSTEM_SOCKET)
            DbusAddress.system(blank::get) shouldBe posix(SYSTEM_SOCKET)
            DbusAddress.system(abstract::get) shouldBe null
            DbusConnectors.descriptors(isNativeAllowed = false) shouldBe null
        }
    }
})
