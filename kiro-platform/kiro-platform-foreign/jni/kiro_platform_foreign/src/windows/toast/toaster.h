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
#include "recent.h"

#include <cstdint>
#include <functional>
#include <memory>
#include <string>
#include <windows.ui.notifications.h>

namespace kiro::toast {

struct Reactions {
    std::function<void(const std::wstring& tag, const std::wstring& arguments)> onActivated;
    std::function<void(const std::wstring& tag, std::int32_t reason)> onDismissed;
    std::function<void(const std::wstring& tag, std::int32_t code)> onFailed;
};

class Toaster {
public:
    Toaster(std::wstring application, Reactions reactions);

    [[nodiscard]] std::int32_t setting() const;
    void show(const std::wstring& tag, const std::wstring& content) const;
    void remove(const std::wstring& tag) const;

private:
    [[nodiscard]] Fate fateOf(const std::wstring& tag, std::int64_t number) const;

    std::wstring application;
    Reactions reactions;
    std::shared_ptr<Recent> recent = std::make_shared<Recent>();
    ComPtr<ABI::Windows::UI::Notifications::IToastNotifier> notifier;
};

}
