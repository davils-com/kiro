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

package com.davils.kiro.gallery.shell

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.davils.kiro.application.addon.navigation.ui.LocalApplication
import com.davils.kiro.application.addon.translation.LanguageChoice
import com.davils.kiro.application.addon.translation.Translation
import com.davils.kiro.application.addon.translation.Translator
import com.davils.kiro.gallery.texts.GalleryTexts
import com.davils.kiro.ui.components.select.Select
import com.davils.kiro.ui.core.translation.text
import kotlinx.coroutines.launch

@Composable
internal fun LanguageSelect() {
    val translator = LocalApplication.current?.run { host.addons.find(Translation) } ?: return
    LanguageSelect(translator)
}

@Composable
internal fun LanguageSelect(translator: Translator) {
    val scope = rememberCoroutineScope()
    val choice by translator.choice.collectAsState()
    val isEnforced by translator.enforcement.collectAsState()
    val name = GalleryTexts.shell.language.text()
    val system = GalleryTexts.shell.systemLanguage.text()
    Select(
        selected = choice.language?.toString() ?: SYSTEM,
        onSelectedChange = { tag ->
            val chosen = translator.choices.firstOrNull { language -> "$language" == tag }
            val wanted = LanguageChoice(language = chosen?.tag, region = choice.region)
            val _ = scope.launch { val _ = translator.choose(wanted) }
        },
        modifier = Modifier.fillMaxWidth().padding(8.dp).semantics { contentDescription = name },
        enabled = !isEnforced,
    ) {
        option(value = SYSTEM, label = system)
        separator()
        translator.choices.forEach { language -> option(value = "$language", label = language.nativeName) }
    }
}

private const val SYSTEM: String = "system"
