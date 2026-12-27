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

#pragma once

#include "base/com.h"
#include "base/subscription.h"

#include <cstdint>
#include <functional>
#include <string>
#include <windows.ui.notifications.h>

namespace kiro::toast {

struct Fate {
    std::function<void(const std::wstring& arguments)> onActivated;
    std::function<void(std::int32_t reason)> onDismissed;
    std::function<void(std::int32_t code)> onFailed;
};

class Shown {
public:
    Shown(ComPtr<ABI::Windows::UI::Notifications::IToastNotification> toast, const Fate& fate);

    [[nodiscard]] ABI::Windows::UI::Notifications::IToastNotification* get() const;

private:
    ComPtr<ABI::Windows::UI::Notifications::IToastNotification> toast;
    Subscription activated;
    Subscription dismissed;
    Subscription failed;
};

}
