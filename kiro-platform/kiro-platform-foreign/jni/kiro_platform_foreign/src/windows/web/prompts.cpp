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

#include "prompts.h"

#include <array>
#include <utility>

namespace kiro::web {

namespace {

constexpr auto KINDS = std::to_array<std::pair<COREWEBVIEW2_PERMISSION_KIND, std::uint8_t>>({
    {COREWEBVIEW2_PERMISSION_KIND_CAMERA, 1},
    {COREWEBVIEW2_PERMISSION_KIND_MICROPHONE, 2},
    {COREWEBVIEW2_PERMISSION_KIND_GEOLOCATION, 4},
    {COREWEBVIEW2_PERMISSION_KIND_NOTIFICATIONS, 8},
});

std::uint8_t maskOf(COREWEBVIEW2_PERMISSION_KIND wanted) {
    for (auto const& [kind, mask] : KINDS) {
        if (kind == wanted) {
            return mask;
        }
    }
    return 0;
}

}

Prompts::Prompts(Line& line) : line(line) {}

void Prompts::connect(ICoreWebView2* page) {
    listen<ICoreWebView2ScriptDialogOpeningEventHandler>(
        page, &ICoreWebView2::add_ScriptDialogOpening,
        [this](ICoreWebView2*, ICoreWebView2ScriptDialogOpeningEventArgs* args) { onDialog(args); });
    listen<ICoreWebView2PermissionRequestedEventHandler>(
        page, &ICoreWebView2::add_PermissionRequested,
        [this](ICoreWebView2*, ICoreWebView2PermissionRequestedEventArgs* args) { onWish(args); });
    ComPtr<ICoreWebView2_27> screen;
    if (SUCCEEDED(page->QueryInterface(IID_PPV_ARGS(&screen)))) {
        listen<ICoreWebView2ScreenCaptureStartingEventHandler>(
            screen.Get(), &ICoreWebView2_27::add_ScreenCaptureStarting,
            [](ICoreWebView2*, ICoreWebView2ScreenCaptureStartingEventArgs* args) {
                must(args->put_Cancel(TRUE));
                must(args->put_Handled(TRUE));
            });
    }
}

void Prompts::onDialog(ICoreWebView2ScriptDialogOpeningEventArgs* args) {
    COREWEBVIEW2_SCRIPT_DIALOG_KIND kind = COREWEBVIEW2_SCRIPT_DIALOG_KIND_ALERT;
    must(args->get_Kind(&kind));
    if (kind == COREWEBVIEW2_SCRIPT_DIALOG_KIND_BEFOREUNLOAD) {
        must(args->Accept());
        return;
    }
    std::string const source = narrowOf(args, &ICoreWebView2ScriptDialogOpeningEventArgs::get_Uri);
    std::string const text = narrowOf(args, &ICoreWebView2ScriptDialogOpeningEventArgs::get_Message);
    std::string const suggestion = narrowOf(args, &ICoreWebView2ScriptDialogOpeningEventArgs::get_DefaultText);
    Dialog dialog{.args = args, .deferral = nullptr};
    must(args->GetDeferral(&dialog.deferral));
    std::uint32_t const id = line.next();
    if (!dialogs.keep(id, dialog)) {
        must(dialog.deferral->Complete());
        return;
    }
    Writer event(Event::Asked);
    event.number(id).byte(static_cast<std::uint8_t>(kind)).words(source).words(text).words(suggestion);
    line.tell(event);
}

void Prompts::answered(std::uint32_t id, bool isConfirmed, std::string_view text) {
    auto const dialog = dialogs.take(id);
    if (!dialog) {
        return;
    }
    if (isConfirmed) {
        must(dialog->args->put_ResultText(toWide(text).c_str()));
        must(dialog->args->Accept());
    }
    must(dialog->deferral->Complete());
}

void Prompts::onWish(ICoreWebView2PermissionRequestedEventArgs* args) {
    must(args->put_State(COREWEBVIEW2_PERMISSION_STATE_DENY));
    ComPtr<ICoreWebView2PermissionRequestedEventArgs3> details;
    must(args->QueryInterface(IID_PPV_ARGS(&details)));
    must(details->put_SavesInProfile(FALSE));
    must(details->put_Handled(TRUE));
    COREWEBVIEW2_PERMISSION_KIND kind = COREWEBVIEW2_PERMISSION_KIND_UNKNOWN_PERMISSION;
    must(args->get_PermissionKind(&kind));
    std::uint8_t const mask = maskOf(kind);
    if (mask == 0) {
        return;
    }
    std::string const source = narrowOf(args, &ICoreWebView2PermissionRequestedEventArgs::get_Uri);
    Wish wish{.args = args, .deferral = nullptr};
    must(args->GetDeferral(&wish.deferral));
    std::uint32_t const id = line.next();
    if (!wishes.keep(id, wish)) {
        must(wish.deferral->Complete());
        return;
    }
    line.tell(Writer(Event::Wished).number(id).byte(mask).words(source));
}

void Prompts::granted(std::uint32_t id, bool isGranted) {
    auto const wish = wishes.take(id);
    if (!wish) {
        return;
    }
    if (isGranted) {
        must(wish->args->put_State(COREWEBVIEW2_PERMISSION_STATE_ALLOW));
    }
    must(wish->deferral->Complete());
}

void Prompts::clear() {
    dialogs.clear();
    wishes.clear();
}

}
