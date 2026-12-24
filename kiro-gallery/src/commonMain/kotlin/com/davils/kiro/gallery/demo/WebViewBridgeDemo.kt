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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.platform.web.bridge.webBridge
import com.davils.kiro.platform.web.engine.WebOptions
import com.davils.kiro.platform.web.page.WebContent
import com.davils.kiro.platform.web.resource.WebResource
import com.davils.kiro.platform.web.resource.WebResources
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.web.view.WebView
import com.davils.kiro.ui.web.view.rememberWebViewState
import kotlinx.io.bytestring.encodeToByteString

private const val VALVE: String = "valve"

private const val PAGE: String = """<!doctype html>
<html lang="en">
<title>Valve B</title>
<style>
  body { margin: 24px; font: 16px system-ui; background: #fff; color: #1b1f24; }
  button { padding: 8px 16px; font: inherit; }
</style>
<h1>Valve B</h1>
<p id="answer" role="status">Nobody asked yet</p>
<button id="shut">Close the valve</button>
<script>
  shut.addEventListener('click', async () => { answer.textContent = await kiro.ask('valve', 'close'); });
  kiro.on('valve', (text) => { answer.textContent = text; });
</script>
</html>"""

private val files: Map<String, String> = mapOf("valve.html" to PAGE)

@Composable
internal fun WebViewBridgeDemo() {
    var heard by remember { mutableStateOf("Nothing heard from the page") }
    val options = remember {
        WebOptions(
            resources = WebResources { path ->
                files[path]?.let { text -> WebResource.of(path = path, bytes = text.encodeToByteString()) }
            },
            bridge = webBridge {
                on(VALVE) { message ->
                    heard = "The page asks: ${message.text}"
                    "The application closed the valve"
                }
            },
        )
    }
    val state = rememberWebViewState(content = WebContent.Resource("valve.html"), options = options)
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        WebView(state = state, modifier = Modifier.fillMaxWidth().height(240.dp), label = "Valve B")
        Text(heard)
        Button(onClick = { state.tell(name = VALVE, text = "The application opened the valve") }) {
            Text("Open the valve")
        }
    }
}
