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
#include "line.h"
#include "pending.h"

#include <WebView2.h>

namespace kiro::web {

class Prompts {
public:
    explicit Prompts(Line& line);

    void connect(ICoreWebView2* page);
    void answered(std::uint32_t id, bool isConfirmed, std::string_view text);
    void granted(std::uint32_t id, bool isGranted);
    void clear();

private:
    struct Dialog {
        ComPtr<ICoreWebView2ScriptDialogOpeningEventArgs> args;
        ComPtr<ICoreWebView2Deferral> deferral;
    };

    struct Wish {
        ComPtr<ICoreWebView2PermissionRequestedEventArgs> args;
        ComPtr<ICoreWebView2Deferral> deferral;
    };

    void onDialog(ICoreWebView2ScriptDialogOpeningEventArgs* args);
    void onWish(ICoreWebView2PermissionRequestedEventArgs* args);

    Line& line;
    Pending<Dialog> dialogs;
    Pending<Wish> wishes;
};

}
