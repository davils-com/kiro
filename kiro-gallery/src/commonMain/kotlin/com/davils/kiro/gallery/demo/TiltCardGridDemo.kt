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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.card.CardDescription
import com.davils.kiro.ui.components.card.CardHeader
import com.davils.kiro.ui.components.card.CardTitle
import com.davils.kiro.ui.effects.tiltcard.TiltCard
import com.davils.kiro.ui.effects.tiltcard.tiltCardStyle

@Composable
internal fun TiltCardGridDemo() {
    val plans = listOf(
        "Starter" to "For one person and a side project.",
        "Team" to "Shared workspaces for up to twenty people.",
        "Enterprise" to "Single sign-on, audit logs and a contract.",
    )
    val gentle = tiltCardStyle().copy(tilt = 5f)
    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        plans.forEach { (name, summary) ->
            TiltCard(modifier = Modifier.width(200.dp), style = gentle) {
                CardHeader(modifier = Modifier.lift(depth = 8.dp)) {
                    CardTitle(name)
                    CardDescription(summary)
                }
            }
        }
    }
}
