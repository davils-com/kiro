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

package com.davils.kiro.platform.foreign.windows

import com.davils.kiro.platform.foreign.isWindowsSystemTest
import com.davils.kore.core.annotation.DavilsInternal
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeIn
import io.kotest.matchers.shouldBe

private const val APP: String = "com.davils.kiro.test"

private const val KEY: String = """Software\Classes\AppUserModelId\com.davils.kiro.test"""

private const val NAME: String = "DisplayName"

private const val TAG: String = "kiro"

private const val UNAVAILABLE: String = "Windows failed with 0x803e0105"

private fun contentOf(text: String): String =
    """<toast><visual><binding template="ToastGeneric"><text>$text</text></binding></visual></toast>"""

private fun use(toaster: WindowsToaster) {
    toaster.show(tag = TAG, content = contentOf("Kiro"))
    toaster.show(tag = TAG, content = contentOf("Grüße 🎵"))
    toaster.setting() shouldBe 0
    toaster.remove(TAG)
}

class WindowsToasterTest : FunSpec({
    test("a toast is shown, replaced and removed, or refused in peace").config(enabled = isWindowsSystemTest) {
        WindowsRegistry.write(key = KEY, name = NAME, value = RegistryValue.Text("Kiro test"))
        try {
            val opened = runCatching { WindowsToaster(application = APP, listener = HeardToasts()) }
            val used = opened.mapCatching(::use)
            used.exceptionOrNull()?.message shouldBeIn listOf(null, UNAVAILABLE)
            opened.onSuccess { toaster ->
                shouldThrow<IllegalStateException> { toaster.show(tag = TAG, content = "<toast") }
                toaster.close()
                toaster.close()
                shouldThrow<IllegalStateException> { toaster.setting() }
            }
        } finally {
            val _ = WindowsRegistry.delete(key = KEY, name = NAME)
        }
    }
})
