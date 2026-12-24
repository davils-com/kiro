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
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.gallery.demo.signal.DemoConversion
import com.davils.kiro.platform.audio.convert.SampleDepth
import com.davils.kiro.ui.audio.waveform.Waveform
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.progress.Progress
import com.davils.kiro.ui.components.segmentgroup.SegmentGroup
import com.davils.kiro.ui.components.text.Text
import kotlinx.coroutines.launch

@Composable
internal fun AudioConverterDemo() {
    val conversion = remember { DemoConversion() }
    val scope = rememberCoroutineScope()
    Column(modifier = Modifier.width(560.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            SegmentGroup(selected = conversion.depth, onSelectedChange = { depth -> conversion.depth = depth }) {
                segment(value = SampleDepth.Bits16) { Text("16 bits") }
                segment(value = SampleDepth.Bits24) { Text("24 bits") }
                segment(value = SampleDepth.Float32) { Text("Float") }
            }
            Button(onClick = { scope.launch { conversion.convert() } }) { Text("Convert to WAV") }
        }
        Progress(value = conversion.progress, label = "Converted", isValueShown = true)
        Text(conversion.summary)
        conversion.peaks?.let { peaks -> Waveform(peaks = peaks) }
    }
}
