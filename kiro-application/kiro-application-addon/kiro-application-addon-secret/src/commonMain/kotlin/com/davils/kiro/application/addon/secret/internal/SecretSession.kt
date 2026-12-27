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
package com.davils.kiro.application.addon.secret.internal

import com.davils.kaddon.core.addon.AddonContext
import com.davils.kaddon.core.addon.AddonId
import com.davils.kaddon.core.health.HealthStatus
import com.davils.katalog.core.FileSystem
import com.davils.kiro.application.addon.secret.SecretVault
import com.davils.kiro.application.addon.secret.SecretsConfiguration
import com.davils.kiro.application.addon.secret.audit.internal.AuditLog
import com.davils.kiro.application.addon.secret.guard.internal.KeyGuards
import com.davils.kiro.application.addon.secret.guard.internal.PlatformKeys
import com.davils.kiro.application.addon.secret.guard.internal.ServiceName
import com.davils.kiro.application.core.passphrase.PassphraseAnswer
import com.davils.kiro.application.core.passphrase.PassphrasePrompt
import com.davils.krypt.core.Environment
import com.davils.krypt.core.environment
import com.davils.krypt.keyset.Keysets
import com.davils.krypt.primitive.Crypto
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.time.Duration

private val APPLICATION: AddonId = AddonId("com.davils.kiro.application")

internal class SecretSession private constructor(
    private val vault: SecretVault,
    private val session: VaultSession,
    private val scope: CoroutineScope,
    private val openWithin: Duration?,
    private val asked: StateFlow<Boolean>,
) {
    private var opening: Job? = null

    suspend fun begin(): SecretVault {
        var isBegun = false
        try {
            openWithin?.let { patience -> open(patience) }
            isBegun = true
            return vault
        } finally {
            if (!isBegun) abandon()
        }
    }

    fun health(): HealthStatus = session.health()

    suspend fun close() {
        opening?.cancel()
        session.close()
    }

    private suspend fun open(patience: Duration) {
        val opened = scope.launch {
            val _ = vault.unlock()
        }
        opening = opened
        val isAnswered = withTimeoutOrNull(patience) {
            opened.join()
            true
        }
        if (isAnswered == null && asked.value) opened.join()
        if (opened.isActive) session.waitOn()
    }

    private fun abandon() {
        opening?.cancel()
        session.abandon()
    }

    companion object {
        fun of(
            context: AddonContext,
            files: FileSystem,
            configuration: SecretsConfiguration,
            keys: PlatformKeys,
        ): SecretSession {
            val telemetry = SecretTelemetry(context)
            val asking = MutableStateFlow(false)
            if (keys.isObstructed) telemetry.obstructed()
            val audit = AuditLog(
                files = files,
                crypto = Crypto(environment { policy = configuration.policy }),
                clock = context.clock,
                configuration = configuration.audit,
                onChange = telemetry::auditChanged,
                onTorn = telemetry::torn,
            )
            val crypto = Crypto(environmentOf(context, configuration, audit))
            val cipher = VaultCipher(Keysets(crypto))
            val guards = KeyGuards(
                configuration = configuration,
                platform = keys,
                prompt = promptOf(context, telemetry, asking),
                crypto = crypto,
                naming = ServiceName(configuration.service ?: "kiro.${context.host.name}"),
            )
            val random = crypto.environment.random
            val store = VaultStore(
                files = VaultFiles(files, keys.isRoaming),
                cipher = cipher,
                guards = guards,
                drafts = VaultDrafts(cipher, random),
                audit = audit,
                telemetry = telemetry,
            )
            val session = VaultSession(
                store = store,
                audit = audit,
                telemetry = telemetry,
                scope = context.scope,
                lockAfter = configuration.lockAfter,
            )
            val vault = SecretVaultImpl(
                session = session,
                store = store,
                cipher = cipher,
                audit = audit,
                telemetry = telemetry,
                clock = context.clock,
                random = random,
            )
            return SecretSession(
                vault = vault,
                session = session,
                scope = context.scope,
                openWithin = configuration.openWithin.takeIf { configuration.isOpenedAtStart },
                asked = asking,
            )
        }

        private fun environmentOf(
            context: AddonContext,
            configuration: SecretsConfiguration,
            audit: AuditLog,
        ): Environment = environment {
            clock = context.clock
            policy = configuration.policy
            tracer = context.tracer
            logger = context.logger
            events(context.events)
            meters(context.meters)
            val isRequired = configuration.audit.isRequired
            audit(required = isRequired, sink = { entry ->
                check(audit.isRecorded(entry)) { "The audit trail did not take the entry" }
            })
        }

        private fun promptOf(
            context: AddonContext,
            telemetry: SecretTelemetry,
            asking: MutableStateFlow<Boolean>,
        ): PassphrasePrompt = PassphrasePrompt { request ->
            telemetry.asking()
            asking.value = true
            val prompt = context.addons.find(APPLICATION, PassphrasePrompt::class)
            prompt?.ask(request) ?: PassphraseAnswer.Unavailable
        }
    }
}
