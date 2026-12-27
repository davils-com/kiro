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

#include "toaster.h"

#include "base/runtime.h"

#include <utility>
#include <windows.data.xml.dom.h>

namespace kiro::toast {

using namespace ABI::Windows::Data::Xml::Dom;
using namespace ABI::Windows::UI::Notifications;

namespace {

constexpr std::wstring_view GROUP = L"kiro";

ComPtr<IToastNotifier> notifierOf(const std::wstring& application) {
    prepare();
    ComPtr<IToastNotifier> notifier;
    auto const manager =
        factoryOf<IToastNotificationManagerStatics>(RuntimeClass_Windows_UI_Notifications_ToastNotificationManager);
    must(manager->CreateToastNotifierWithId(textOf(application).get(), &notifier));
    return notifier;
}

ComPtr<IToastNotification> toastOf(const std::wstring& tag, const std::wstring& content) {
    auto const document = instanceOf<IXmlDocument>(RuntimeClass_Windows_Data_Xml_Dom_XmlDocument);
    must(as<IXmlDocumentIO>(document)->LoadXml(textOf(content).get()));
    ComPtr<IToastNotification> toast;
    auto const factory = factoryOf<IToastNotificationFactory>(RuntimeClass_Windows_UI_Notifications_ToastNotification);
    must(factory->CreateToastNotification(document.Get(), &toast));
    auto const named = as<IToastNotification2>(toast);
    must(named->put_Tag(textOf(tag).get()));
    must(named->put_Group(textOf(GROUP).get()));
    return toast;
}

}

Toaster::Toaster(std::wstring application, Reactions reactions)
    : application(std::move(application)), reactions(std::move(reactions)), notifier(notifierOf(this->application)) {}

std::int32_t Toaster::setting() const {
    auto setting = NotificationSetting_Enabled;
    must(notifier->get_Setting(&setting));
    return static_cast<std::int32_t>(setting);
}

void Toaster::show(const std::wstring& tag, const std::wstring& content) const {
    auto const toast = std::make_shared<Shown>(toastOf(tag, content), fateOf(tag));
    recent->keep(tag, toast);
    HRESULT const result = notifier->Show(toast->get());
    if (FAILED(result)) {
        recent->drop(tag);
    }
    must(result);
}

void Toaster::remove(const std::wstring& tag) const {
    recent->drop(tag);
    auto const manager =
        factoryOf<IToastNotificationManagerStatics2>(RuntimeClass_Windows_UI_Notifications_ToastNotificationManager);
    ComPtr<IToastNotificationHistory> history;
    must(manager->get_History(&history));
    must(history->RemoveGroupedTagWithId(textOf(tag).get(), textOf(GROUP).get(), textOf(application).get()));
}

Fate Toaster::fateOf(const std::wstring& tag) const {
    auto const forget = [known = std::weak_ptr(recent), tag] {
        if (auto const toasts = known.lock()) {
            toasts->drop(tag);
        }
    };
    return {
        .onActivated =
            [forget, tag, tell = reactions.onActivated](const std::wstring& arguments) {
                forget();
                tell(tag, arguments);
            },
        .onDismissed =
            [forget, tag, tell = reactions.onDismissed](std::int32_t reason) {
                if (reason == ToastDismissalReason_UserCanceled) {
                    forget();
                }
                tell(tag, reason);
            },
        .onFailed =
            [forget, tag, tell = reactions.onFailed](std::int32_t code) {
                forget();
                tell(tag, code);
            },
    };
}

}
