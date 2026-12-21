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
package com.davils.kiro.gallery.demo

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.application.addon.navigation.ui.LocalApplication
import com.davils.kiro.application.addon.secret.SecretFailure
import com.davils.kiro.application.addon.secret.SecretName
import com.davils.kiro.application.addon.secret.SecretVault
import com.davils.kiro.application.addon.secret.read
import com.davils.kiro.application.addon.secret.write
import com.davils.kiro.gallery.vault.DemoVault
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.field.Field
import com.davils.kiro.ui.components.field.FieldLabel
import com.davils.kiro.ui.components.field.FieldOrientation
import com.davils.kiro.ui.components.input.Input
import com.davils.kiro.ui.components.input.InputOptions
import com.davils.kiro.ui.components.switch.Switch
import com.davils.kiro.ui.components.text.Text
import com.davils.kore.core.outcome.Outcome
import com.davils.kore.core.outcome.fold
import com.davils.krypt.core.SecretText
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private val Password: SecretName = SecretName("database/password")

@Composable
internal fun SecretsDemo() {
    var hasKeychain by remember { mutableStateOf(true) }
    Column(modifier = Modifier.width(460.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Field(orientation = FieldOrientation.Horizontal) {
            Switch(checked = hasKeychain, onCheckedChange = { isOn -> hasKeychain = isOn })
            FieldLabel("This computer has a keychain")
        }
        key(hasKeychain) { Vault(hasKeychain) }
    }
}

@Composable
private fun Vault(hasKeychain: Boolean) {
    val gallery = LocalApplication.current
    val demo = remember { DemoVault.of(gallery = gallery, hasKeychain = hasKeychain) }
    var vault by remember { mutableStateOf<SecretVault?>(null) }
    LaunchedEffect(demo) {
        try {
            demo.start()
            vault = demo.secrets
            awaitCancellation()
        } finally {
            withContext(NonCancellable) { demo.stop() }
        }
    }
    vault?.let { found -> Controls(found) }
}

@Composable
private fun Controls(vault: SecretVault) {
    val scope = rememberCoroutineScope()
    val state by vault.state.collectAsState()
    var value by remember { mutableStateOf("") }
    var last by remember { mutableStateOf("Nothing was done yet.") }
    val perform = { call: suspend () -> String -> val _ = scope.launch { last = call() } }
    Field {
        FieldLabel("Password of the database")
        Input(
            value = value,
            onValueChange = { text -> value = text },
            modifier = Modifier.fillMaxWidth(),
            options = InputOptions(isSecure = true),
        )
    }
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        Button(onClick = { perform { saved(vault, value) } }, enabled = value.isNotEmpty()) { Text("Save") }
        Action("Read") { perform { read(vault) } }
        Action("Lock") {
            perform {
                vault.lock()
                "The keys left the memory."
            }
        }
        Action("New keys") { perform { told(vault.maintenance.rotate()) { "Every secret was encrypted again." } } }
        Action("Check the audit") { perform { told(vault.maintenance.verifyAudit()) { report -> "$report" } } }
    }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("The vault is $state, protected by ${vault.protection ?: "nothing yet"}.")
    }
    Text(last)
}

@Composable
private fun Action(label: String, onClick: () -> Unit) {
    Button(onClick = onClick, variant = ButtonVariant.Outline) { Text(label) }
}

private suspend fun saved(vault: SecretVault, value: String): String {
    val written = SecretText.of(value).use { secret -> vault.write(name = Password, secret = secret) }
    return told(written) { description -> "Saved as version ${description.version}." }
}

private suspend fun read(vault: SecretVault): String {
    val length = vault.read(Password) { secret -> secret.length }
    return told(length) { count -> "Read a password of $count characters." }
}

private fun <T> told(outcome: Outcome<T, SecretFailure>, text: (T) -> String): String =
    outcome.fold(onSuccess = text, onFailure = { failure -> "Refused: $failure" })
