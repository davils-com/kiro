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
package com.davils.kiro.application.addon.secret.audit.internal

import com.davils.krypt.core.audit.AuditAction

internal object AuditEntries {
    val OPEN: AuditAction = AuditAction("vault.open")

    val LOCK: AuditAction = AuditAction("vault.lock")

    val ROTATE: AuditAction = AuditAction("vault.rotate")

    val PASSPHRASE: AuditAction = AuditAction("vault.passphrase")

    val RESTORE: AuditAction = AuditAction("vault.restore")

    val RESET: AuditAction = AuditAction("vault.reset")

    val READ: AuditAction = AuditAction("secret.read")

    val WRITE: AuditAction = AuditAction("secret.write")

    val DELETE: AuditAction = AuditAction("secret.delete")

    val VERIFY: AuditAction = AuditAction("audit.verify")

    val LIST: AuditAction = AuditAction("secret.list")

    val SEAL: AuditAction = AuditAction("audit.seal")

    val CONTINUE: AuditAction = AuditAction("audit.continue")
}
