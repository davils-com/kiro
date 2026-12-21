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
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.pagination.Pagination
import com.davils.kiro.ui.components.pagination.PaginationLink
import com.davils.kiro.ui.components.pagination.PaginationNext
import com.davils.kiro.ui.components.pagination.PaginationPrevious
import com.davils.kiro.ui.components.text.Text

private const val PAGE_SIZE: Int = 4

private val invoices: List<String> = List(size = 12) { index -> "Invoice ${index + 1}" }

@Composable
internal fun PaginationListDemo() {
    var page by remember { mutableIntStateOf(1) }
    val pages = invoices.chunked(PAGE_SIZE)
    Column(modifier = Modifier.width(360.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        pages[page - 1].forEach { invoice -> Text(invoice) }
        Pagination {
            PaginationPrevious(onClick = { page -= 1 }, enabled = page > 1)
            pages.indices.forEach { index ->
                PaginationLink(onClick = { page = index + 1 }, isActive = index + 1 == page) { Text("${index + 1}") }
            }
            PaginationNext(onClick = { page += 1 }, enabled = page < pages.size)
        }
    }
}
