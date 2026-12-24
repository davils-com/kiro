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

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.platform.web.page.WebContent
import com.davils.kiro.ui.web.view.WebView
import com.davils.kiro.ui.web.view.rememberWebViewState

private const val TANK: String = """<!doctype html>
<html lang="en">
<title>Tank 4</title>
<style>
  body { margin: 0; padding: 24px; font: 16px system-ui; background: #fff; color: #1b1f24; }
  .tank { position: relative; height: 140px; border: 2px solid #57606a; border-radius: 12px; overflow: hidden; }
  .water { position: absolute; inset: auto 0 0; background: linear-gradient(#54aeff, #0969da); transition: height .4s; }
  label { display: block; margin: 16px 0 4px; }
  input { width: 100%; }
</style>
<h1>Tank 4</h1>
<div class="tank"><div class="water" id="water"></div></div>
<label for="level">Level: <output id="shown"></output></label>
<input id="level" type="range" min="0" max="100" value="60">
<script>
  const show = () => {
    water.style.height = level.value + '%';
    shown.value = level.value + ' %';
  };
  level.addEventListener('input', show);
  show();
</script>
</html>"""

@Composable
internal fun WebViewDemo() {
    WebView(
        state = rememberWebViewState(content = WebContent.Text(TANK)),
        modifier = Modifier.fillMaxWidth().height(400.dp),
        label = "Tank 4",
    )
}
