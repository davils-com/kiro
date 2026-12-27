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

#include "shown.h"

#include "base/runtime.h"

#include <utility>

namespace kiro::toast {

using namespace ABI::Windows::UI::Notifications;

Shown::Shown(ComPtr<IToastNotification> toast, const Fate& fate)
    : toast(std::move(toast)),
      activated(this->toast, &IToastNotification::add_Activated, &IToastNotification::remove_Activated,
                [onActivated = fate.onActivated](auto* /*sender*/, IInspectable* event) {
                    auto const pressed = as<IToastActivatedEventArgs>(event);
                    onActivated(readFrom(pressed.Get(), &IToastActivatedEventArgs::get_Arguments));
                }),
      dismissed(this->toast, &IToastNotification::add_Dismissed, &IToastNotification::remove_Dismissed,
                [onDismissed = fate.onDismissed](auto* /*sender*/, IToastDismissedEventArgs* event) {
                    auto reason = ToastDismissalReason_UserCanceled;
                    must(event->get_Reason(&reason));
                    onDismissed(static_cast<std::int32_t>(reason));
                }),
      failed(this->toast, &IToastNotification::add_Failed, &IToastNotification::remove_Failed,
             [onFailed = fate.onFailed](auto* /*sender*/, IToastFailedEventArgs* event) {
                 HRESULT code = E_FAIL;
                 must(event->get_ErrorCode(&code));
                 onFailed(static_cast<std::int32_t>(code));
             }) {}

IToastNotification* Shown::get() const {
    return toast.Get();
}

}
