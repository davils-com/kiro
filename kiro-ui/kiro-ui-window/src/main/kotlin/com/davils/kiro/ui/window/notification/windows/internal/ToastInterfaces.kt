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

package com.davils.kiro.ui.window.notification.windows.internal

import java.util.UUID

internal object ToastInterfaces {
    const val MANAGER: String = "Windows.UI.Notifications.ToastNotificationManager"
    const val TOAST: String = "Windows.UI.Notifications.ToastNotification"
    const val DOCUMENT: String = "Windows.Data.Xml.Dom.XmlDocument"

    val managerStatics: UUID = UUID.fromString("50ac103f-d235-4598-bbef-98fe4d1a3ad4")
    val managerStatics2: UUID = UUID.fromString("7ab93c52-0e48-4750-ba9d-1a4113981847")
    val toastFactory: UUID = UUID.fromString("04124b20-82c6-4229-b109-fd9ed4662b53")
    val taggedToast: UUID = UUID.fromString("9dfb9fd1-143a-490e-90bf-b9fba7132de7")
    val activatedArguments: UUID = UUID.fromString("e3bf92f3-c197-436f-8265-0625824f8dac")
    val dismissedArguments: UUID = UUID.fromString("3f89d935-d9cb-4538-a0f0-ffe7659938f8")
    val documentText: UUID = UUID.fromString("6cd0e74e-ee65-4489-9ebf-ca43e87ba637")
    val document: UUID = UUID.fromString("f7f3a506-1e87-42d6-bcfb-b8c809fa5494")
    val activatedHandler: UUID = UUID.fromString("ab54de2d-97d9-5528-b6ad-105afe156530")
    val dismissedHandler: UUID = UUID.fromString("61c2402f-0ed0-5a18-ab69-59f4aa99a368")

    const val CREATE_NOTIFIER_WITH_ID: Int = 7
    const val GET_HISTORY: Int = 6
    const val CREATE_TOAST: Int = 6
    const val LOAD_XML: Int = 6
    const val SHOW: Int = 6
    const val GET_SETTING: Int = 8
    const val ADD_DISMISSED: Int = 9
    const val ADD_ACTIVATED: Int = 11
    const val PUT_TAG: Int = 6
    const val GET_TAG: Int = 7
    const val PUT_GROUP: Int = 8
    const val REMOVE_WITH_ID: Int = 8
    const val GET_ARGUMENTS: Int = 6
    const val GET_REASON: Int = 6
}
