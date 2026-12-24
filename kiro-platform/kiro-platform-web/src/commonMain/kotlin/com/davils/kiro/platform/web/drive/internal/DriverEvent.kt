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

package com.davils.kiro.platform.web.drive.internal

import com.davils.kiro.platform.web.address.WebOrigin
import com.davils.kiro.platform.web.page.WebDialogKind
import com.davils.kiro.platform.web.page.WebFailure

internal sealed interface DriverEvent {
    class Moved(val address: String) : DriverEvent

    class Renamed(val address: String) : DriverEvent

    object Strayed : DriverEvent

    class Loaded(val address: String) : DriverEvent

    class Titled(val title: String) : DriverEvent

    class Progressed(val isLoading: Boolean, val progress: Float) : DriverEvent

    class Remembered(val hasPrevious: Boolean, val hasNext: Boolean) : DriverEvent

    class Failed(val failure: WebFailure) : DriverEvent

    class Refused(val address: String) : DriverEvent

    class Called(val origin: WebOrigin?, val text: String) : DriverEvent

    class Offered(val address: String, val name: String) : DriverEvent

    class Asked(
        val kind: WebDialogKind,
        val origin: WebOrigin?,
        val text: String,
        val suggestion: String = "",
        val onAnswer: (String?) -> Unit,
    ) : DriverEvent
}
