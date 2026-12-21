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

import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.ai.queue.Queue
import com.davils.kiro.ui.ai.queue.QueueItem
import com.davils.kiro.ui.ai.queue.QueueSection
import com.davils.kiro.ui.components.attachment.Attachment
import com.davils.kiro.ui.components.attachment.AttachmentContent
import com.davils.kiro.ui.components.attachment.AttachmentSize
import com.davils.kiro.ui.components.attachment.AttachmentTitle

@Composable
internal fun QueueAttachmentsDemo() {
    Queue(modifier = Modifier.width(480.dp)) {
        QueueSection(title = "Waiting for review", count = 2) {
            QueueItem(
                text = "Update the firewall rules",
                description = "Opens 443 for the new load balancer",
                attachments = { File(name = "rules.diff") },
            )
            QueueItem(
                text = "Renew the wildcard certificate",
                description = "Expires in 9 days",
                attachments = {
                    File(name = "csr.pem")
                    File(name = "chain.pem")
                },
            )
        }
        QueueSection(title = "Archived", count = 1, initiallyExpanded = false) {
            QueueItem(text = "Rotate the database passwords")
        }
    }
}

@Composable
private fun File(name: String) {
    Attachment(size = AttachmentSize.Xs) { AttachmentContent { AttachmentTitle(text = name) } }
}
