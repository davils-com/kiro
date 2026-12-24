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

package com.davils.kiro.platform.web.drive.internal.remote

import com.davils.kiro.platform.web.drive.internal.BridgeScript
import com.davils.kiro.platform.web.engine.WebOptions
import com.davils.kiro.platform.web.policy.WebPermission
import com.davils.kiro.platform.web.policy.WebPolicy
import com.davils.kiro.platform.web.policy.WebProfile

internal class RemoteSetup(
    options: WebOptions,
    val dialect: RemoteDialect,
    private val folders: (WebProfile.Stored) -> String,
) {
    private val policy: WebPolicy = options.policy

    fun message(): ByteArray {
        val profile = policy.profile as? WebProfile.Stored
        val message = RemoteMessage(RemoteCommand.Open).number(flags())
        message.text(profile?.let(folders).orEmpty())
        message.text(dialect.filterOf(policy))
        message.text(dialect.guardOf(policy) + bridge())
        message.text(dialect.relay)
        return message.sealed()
    }

    private fun bridge(): String =
        BridgeScript.of(rules = policy.bridge, connect = dialect.connect, here = dialect.here)

    private fun flags(): Int {
        val isCapturing = capturing.any { permission -> policy.permissions[permission]?.isEmpty == false }
        val flags = mapOf(
            SCRIPT to policy.isScriptAllowed,
            INSPECTABLE to policy.isInspectable,
            CAPTURE to isCapturing,
            PEERS to policy.resources.isAnySecure,
        )
        return flags.filterValues { isSet -> isSet }.keys.sum()
    }

    companion object {
        const val RECEIVE: String = "__kiroReceive"

        private const val SCRIPT: Int = 1
        private const val INSPECTABLE: Int = 2
        private const val CAPTURE: Int = 4
        private const val PEERS: Int = 8

        private val capturing: List<WebPermission> = listOf(WebPermission.Camera, WebPermission.Microphone)
    }
}
