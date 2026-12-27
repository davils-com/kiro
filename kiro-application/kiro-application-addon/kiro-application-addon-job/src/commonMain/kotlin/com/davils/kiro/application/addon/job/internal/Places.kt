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

package com.davils.kiro.application.addon.job.internal

import com.davils.katalog.core.path.Path
import com.davils.kron.core.JobId

internal object Places {
    val directory: Path = Path.parse("state://jobs")

    val guard: Path = Path.parse("state://jobs/jobs.lock")

    fun recordOf(id: JobId): Path = Path.parse("state://jobs/${id.value}.yaml")

    fun markOf(id: JobId): Path = Path.parse("state://jobs/${id.value}.run")

    fun temporaryOf(id: JobId): Path = Path.parse("state://jobs/${id.value}.yaml.tmp")
}
