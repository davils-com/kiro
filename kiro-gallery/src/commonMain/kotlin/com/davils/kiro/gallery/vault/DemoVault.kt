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
package com.davils.kiro.gallery.vault

import com.davils.kaddon.core.addon.AddonId
import com.davils.kaddon.core.addon.createAddon
import com.davils.katalog.core.memory.memoryProvider
import com.davils.katalog.core.path.Scheme
import com.davils.kiro.application.addon.filesystem.FileSystem
import com.davils.kiro.application.addon.secret.SecretVault
import com.davils.kiro.application.addon.secret.Secrets
import com.davils.kiro.application.core.Application
import com.davils.kiro.application.core.kiro
import com.davils.kiro.application.core.passphrase.ApplicationPassphrases
import com.davils.kiro.application.core.passphrase.PassphraseAnswer
import com.davils.kiro.application.core.passphrase.PassphrasePrompt
import com.davils.kore.core.version.SemanticVersion
import kotlin.time.Duration.Companion.minutes

private val Host: AddonId = AddonId("com.davils.kiro.application")

internal class DemoVault private constructor(private val application: Application) {
    val secrets: SecretVault? get() = application.host.addons.find(Secrets)

    suspend fun start() {
        val _ = application.start()
    }

    suspend fun stop() {
        val _ = application.stop()
    }

    companion object {
        fun of(gallery: Application?, hasKeychain: Boolean): DemoVault {
            val prompt = PassphrasePrompt { request ->
                val asked = gallery?.run { host.addons.find(Host, PassphrasePrompt::class) }
                asked?.ask(request) ?: PassphraseAnswer.Unavailable
            }
            val passphrases = createAddon(id = "com.davils.kiro.gallery.passphrases") {
                extend(ApplicationPassphrases, prompt)
                start { prompt }
            }
            val application = kiro {
                identity {
                    name = "kiro-gallery-vault"
                    version = SemanticVersion(major = 1, minor = 0, patch = 0)
                }
                kaddon {
                    timeouts { start = 5.minutes }
                    install(passphrases)
                    install(FileSystem) {
                        isStorageMounted = false
                        katalog {
                            listOf("data", "logs").forEach { area ->
                                mount(Scheme.of(area)) { provider = memoryProvider() }
                            }
                        }
                    }
                    install(Secrets) {
                        isOpenedAtStart = false
                        if (hasKeychain) keychain = DemoKeychain()
                        if (!hasKeychain) withoutKeychain()
                    }
                }
            }
            return DemoVault(application)
        }
    }
}
