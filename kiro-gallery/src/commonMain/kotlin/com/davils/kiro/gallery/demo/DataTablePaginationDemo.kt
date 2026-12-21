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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonSize
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.datatable.DataTable
import com.davils.kiro.ui.components.datatable.DataTableColumn
import com.davils.kiro.ui.components.datatable.rememberDataTableState
import com.davils.kiro.ui.components.datatable.view
import com.davils.kiro.ui.components.text.Text

private const val PAYMENTS: Int = 8
private const val PAGE_SIZE: Int = 3

private val payments: List<Payment> = List(PAYMENTS) { index ->
    Payment(email = "customer-${index + 1}@example.com", status = "Success", amount = "${index + 1}9.00")
}

private val columns: List<DataTableColumn<Payment>> = listOf(
    DataTableColumn(header = "Email") { payment -> Text(payment.email) },
    DataTableColumn(header = "Status") { payment -> Text(payment.status) },
    DataTableColumn(header = "Amount") { payment -> Text(payment.amount) },
)

@Composable
internal fun DataTablePaginationDemo() {
    val state = rememberDataTableState<Payment>(pageSize = PAGE_SIZE)
    val view = state.view(data = payments, columns = columns)
    Column(modifier = Modifier.width(560.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        DataTable(
            data = payments,
            columns = columns,
            key = { payment -> payment.email },
            modifier = Modifier.fillMaxWidth(),
            state = state,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("Page ${view.page + 1} of ${view.pageCount}", modifier = Modifier.weight(1f))
            Button(
                onClick = { state.showPage(view.page - 1) },
                variant = ButtonVariant.Outline,
                size = ButtonSize.Sm,
                enabled = view.hasPreviousPage,
            ) { Text("Previous") }
            Button(
                onClick = { state.showPage(view.page + 1) },
                variant = ButtonVariant.Outline,
                size = ButtonSize.Sm,
                enabled = view.hasNextPage,
            ) { Text("Next") }
        }
    }
}
