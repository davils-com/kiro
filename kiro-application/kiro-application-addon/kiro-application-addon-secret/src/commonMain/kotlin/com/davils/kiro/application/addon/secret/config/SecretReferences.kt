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
package com.davils.kiro.application.addon.secret.config

import com.davils.kiro.application.addon.config.ConfigBuilder
import com.davils.kiro.application.addon.secret.config.internal.SecretConnector
import com.davils.konfig.core.ConfigurationLimits

/**
 * The scheme of a reference to a secret of the vault, as in `${secret:database/password}`.
 *
 * @since 1.0.0
 */
public const val SECRET_SCHEME: String = "secret"

/**
 * Resolves references such as `${secret:database/password}` from the vault, at most once, for an application
 * with the addon [com.davils.kiro.application.addon.secret.Secrets].
 *
 * The vault opens before the configurations. A secret that is not there, has ended or cannot be read leaves its
 * reference unresolved: at the start, the configuration then refuses the start of the application; while the
 * application runs, it keeps its last good values. A vault that has to ask the user has a minute to answer, which a
 * later `secrets { timeout = … }` changes.
 *
 * A configuration that changes while the application runs never asks for the passphrase. When the vault is locked then,
 * such as after `lockAfter`, the change waits, which the log tells, and applies as soon as the vault is open again. A
 * change the application makes itself with `update` is refused until then, so open the vault first with
 * [com.davils.kiro.application.addon.secret.SecretVault.unlock].
 *
 * Konfig hands the value to the model as a `String`, which nobody can overwrite in memory. Where that matters, read the
 * secret from the [com.davils.kiro.application.addon.secret.SecretVault] at the moment it is used.
 *
 * @since 1.0.0
 */
public fun ConfigBuilder.secretVault() {
    val connector = SecretConnector()
    connect(connector)
    secrets {
        timeout = ConfigurationLimits.MAX_SECRET_TIMEOUT
        resolver(connector)
    }
}
