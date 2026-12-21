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

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.davils.kiro.ui.components.breadcrumb.Breadcrumb
import com.davils.kiro.ui.components.breadcrumb.BreadcrumbItem
import com.davils.kiro.ui.components.breadcrumb.BreadcrumbLink
import com.davils.kiro.ui.components.breadcrumb.BreadcrumbPage
import com.davils.kiro.ui.components.breadcrumb.BreadcrumbSeparator
import com.davils.kiro.ui.components.dropdownmenu.DropdownMenu
import com.davils.kiro.ui.icons.Icon
import com.davils.kiro.ui.icons.lucide.ChevronDown
import com.davils.kiro.ui.icons.lucide.Lucide

private val sections: List<String> = listOf("Components", "Documentation", "Themes")

@Composable
internal fun BreadcrumbDropdownDemo() {
    var isOpen by remember { mutableStateOf(false) }
    var section by remember { mutableStateOf(sections.first()) }
    Breadcrumb {
        BreadcrumbItem { BreadcrumbLink(text = "Home", onClick = {}) }
        BreadcrumbSeparator()
        DropdownMenu(
            expanded = isOpen,
            onExpandedChange = { open -> isOpen = open },
            trigger = {
                BreadcrumbItem {
                    BreadcrumbLink(text = section, onClick = { isOpen = true })
                    Icon(icon = Lucide.ChevronDown, contentDescription = null)
                }
            },
        ) {
            sections.forEach { name -> item(label = name, onClick = { section = name }) }
        }
        BreadcrumbSeparator()
        BreadcrumbItem { BreadcrumbPage(text = "Breadcrumb") }
    }
}
