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
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.application.addon.job.JobBoard
import com.davils.kiro.application.addon.job.JobHandle
import com.davils.kiro.application.addon.job.JobResult
import com.davils.kiro.application.addon.job.JobStatus
import com.davils.kiro.gallery.jobs.DemoJobs
import com.davils.kiro.gallery.jobs.SharedStorage
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.field.Field
import com.davils.kiro.ui.components.field.FieldLabel
import com.davils.kiro.ui.components.field.FieldOrientation
import com.davils.kiro.ui.components.switch.Switch
import com.davils.kiro.ui.components.text.Text
import com.davils.kron.core.JobRun
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
internal fun JobsDemo() {
    val storage = remember { SharedStorage() }
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("Two instances share one storage. Only the one that holds the lock runs the persistent report.")
        Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
            Instance(name = "A", storage = storage)
            Instance(name = "B", storage = storage)
        }
    }
}

@Composable
private fun Instance(name: String, storage: SharedStorage) {
    var isRunning by remember { mutableStateOf(true) }
    Column(modifier = Modifier.width(320.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Field(orientation = FieldOrientation.Horizontal) {
            Switch(checked = isRunning, onCheckedChange = { isOn -> isRunning = isOn })
            FieldLabel("Instance $name runs")
        }
        if (isRunning) key(name) { Running(name = name, storage = storage) }
    }
}

@Composable
private fun Running(name: String, storage: SharedStorage) {
    val demo = remember { DemoJobs.of(name = name, storage = storage) }
    var board by remember { mutableStateOf<JobBoard?>(null) }
    LaunchedEffect(demo) {
        try {
            demo.start()
            board = demo.board
            awaitCancellation()
        } finally {
            withContext(NonCancellable) { demo.stop() }
        }
    }
    board?.let { found -> Board(found) }
}

@Composable
private fun Board(board: JobBoard) {
    val jobs by board.jobs.collectAsState()
    val isExclusive by board.exclusivity.collectAsState()
    Text("Holds the lock.".takeIf { isExclusive } ?: "Waits in standby.")
    jobs.forEach { job -> key(job.id.value) { Job(job) } }
}

@Composable
private fun Job(job: JobHandle) {
    val scope = rememberCoroutineScope()
    val status by job.status.collectAsState()
    val run by job.lastRun.collectAsState()
    var told by remember { mutableStateOf("") }
    val perform = { call: suspend () -> JobResult -> val _ = scope.launch { told = "${call()}" } }
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text("${job.id}: ${describe(status)}")
        Text(describe(run))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            itemVerticalAlignment = Alignment.CenterVertically,
        ) {
            Action("Pause") { perform { job.pause() } }
            Action("Resume") { perform { job.resume() } }
            Action("Run now") { perform { job.runNow() } }
        }
        Text(told)
    }
}

@Composable
private fun Action(label: String, onClick: () -> Unit) {
    Button(onClick = onClick, variant = ButtonVariant.Outline) { Text(label) }
}

private fun describe(run: JobRun?): String {
    val last = run ?: return "No run yet"
    return "Last run ${last.outcome} after ${last.duration.inWholeMilliseconds} ms"
}

private fun describe(status: JobStatus): String = when (status) {
    JobStatus.Pending -> "pending"
    is JobStatus.Waiting -> "waits until ${status.next}"
    JobStatus.Running -> "runs"
    JobStatus.Paused -> "paused"
    JobStatus.Disabled -> "disabled by the settings"
    JobStatus.Standby -> "in standby"
    JobStatus.Completed -> "completed"
}
