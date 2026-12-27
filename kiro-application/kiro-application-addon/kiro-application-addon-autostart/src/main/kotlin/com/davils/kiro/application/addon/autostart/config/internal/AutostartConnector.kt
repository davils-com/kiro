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

package com.davils.kiro.application.addon.autostart.config.internal

import com.davils.kaddon.core.addon.AddonContext
import com.davils.kaddon.core.addon.AddonSetup
import com.davils.kaml.document.pointer.JsonPointer
import com.davils.kiro.application.addon.autostart.Autostart
import com.davils.kiro.application.addon.autostart.internal.AutostartOverlay
import com.davils.kiro.application.addon.autostart.internal.AutostartOverlays
import com.davils.kiro.application.addon.autostart.internal.Desire
import com.davils.kiro.application.addon.autostart.internal.KeptWish
import com.davils.kiro.application.addon.autostart.internal.WishKeeper
import com.davils.kiro.application.addon.config.ConfigConfiguration
import com.davils.kiro.application.addon.config.ConfigConnector
import com.davils.kiro.application.addon.config.ConfigDeclaration
import com.davils.kiro.application.addon.config.Configs
import com.davils.kiro.application.addon.config.configurationOf
import com.davils.konfig.core.ConfigDefinition
import com.davils.konfig.core.configuration
import com.davils.konfig.core.origin.ConfigScope
import com.davils.konfig.core.policy.OnPlaintextSecret
import com.davils.konfig.core.policy.OnUnknown
import com.davils.konfig.store.ConfigResult
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicReference
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds
import com.davils.konfig.store.Config as LiveConfig

private val ENABLED: JsonPointer = JsonPointer.of("enabled")

private val ENFORCEMENT_INTERVAL: Duration = 2.seconds

private val LOCKED: JsonPointer = JsonPointer.of("locked")

internal val autostartConfiguration: ConfigDefinition<AutostartSettings> = configuration("autostart") {
    policies {
        onUnknown = OnUnknown.Fail
        onPlaintextSecret = OnPlaintextSecret.Refuse
    }
}

internal class AutostartConnector : ConfigConnector {
    private val overlay: AutostartOverlay = AutostartOverlay()

    override val name: String get() = "autostart"

    override val configurations: List<ConfigDeclaration<*>> =
        listOf(configurationOf(autostartConfiguration) { isProfiled = false })

    override val isApplied: Boolean get() = true

    override fun AddonSetup<ConfigConfiguration, Configs>.declare() {
        val _ = requires(Autostart)
        extend(AutostartOverlays, overlay)
    }

    override suspend fun start(context: AddonContext, configs: Configs) {
        val config = configs.await(autostartConfiguration)
        overlay.keeper.set(WishKeeper { isWished -> kept(config, isWished) })
        overlay.follow.set { follow(config) }
        follow(config)
        val _ = context.scope.launch {
            while (true) {
                delay(ENFORCEMENT_INTERVAL)
                follow(config)
            }
        }
        val _ = context.scope.launch(start = CoroutineStart.UNDISPATCHED) {
            config.value.collect { _ -> follow(config) }
        }
    }

    override fun toString(): String = "AutostartConnector"

    private fun desireOf(config: LiveConfig<AutostartSettings>, settings: AutostartSettings): Desire {
        val isPolicy = config.isEnforced(ENABLED)
        return Desire(
            isPolicyOn = settings.isEnabled.takeIf { isPolicy },
            isLocked = config.isEnforced(LOCKED) && settings.isLocked,
            isWished = settings.isWished ?: settings.isEnabled.takeUnless { isPolicy },
        )
    }

    @Synchronized
    private fun follow(config: LiveConfig<AutostartSettings>) {
        overlay.desire.value = desireOf(config, config.value.value)
    }

    private suspend fun kept(config: LiveConfig<AutostartSettings>, isWished: Boolean): KeptWish? {
        val before = AtomicReference<Boolean?>(null)
        val isKept = updated(config) { found ->
            before.set(found.isWished)
            isWished
        }
        return KeptWish { updated(config) { _ -> before.get() } }.takeIf { isKept }
    }

    private suspend fun updated(
        config: LiveConfig<AutostartSettings>,
        wish: (AutostartSettings) -> Boolean?,
    ): Boolean {
        val result = config.update(ConfigScope.User) { found -> found.withWish(wish(found)) }
        follow(config)
        return result is ConfigResult.Applied || result is ConfigResult.Unchanged || result is ConfigResult.Recorded
    }
}
