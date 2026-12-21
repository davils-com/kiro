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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.table.Table
import com.davils.kiro.ui.components.text.Text

private val payments: List<Payment> = listOf(
    Payment(email = "ada@example.com", status = "Paid", amount = "316.00"),
    Payment(email = "alan@example.com", status = "Pending", amount = "242.00"),
    Payment(email = "grace@example.com", status = "Paid", amount = "837.00"),
)

@Composable
internal fun TableSelectionDemo() {
    var selected by remember { mutableStateOf("alan@example.com") }
    Table(modifier = Modifier.width(560.dp)) {
        caption("Click a row to select it.")
        header {
            cell { Text("Customer") }
            cell { Text("Status") }
            cell(alignment = Alignment.End) { Text("Amount") }
        }
        payments.forEach { payment ->
            row(isSelected = payment.email == selected, onClick = { selected = payment.email }) {
                cell { Text(payment.email) }
                cell { Text(payment.status) }
                cell(alignment = Alignment.End) { Text(payment.amount) }
            }
        }
    }
}
