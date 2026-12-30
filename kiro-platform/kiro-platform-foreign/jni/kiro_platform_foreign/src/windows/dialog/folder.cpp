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

#include "folder.h"

#include "base/com.h"

#include <shobjidl.h>

namespace kiro::dialog {

namespace {

class Apartment {
public:
    Apartment() {
        must(CoInitializeEx(nullptr, COINIT_APARTMENTTHREADED | COINIT_DISABLE_OLE1DDE));
    }
    Apartment(const Apartment&) = delete;
    Apartment(Apartment&&) = delete;
    Apartment& operator=(const Apartment&) = delete;
    Apartment& operator=(Apartment&&) = delete;
    ~Apartment() {
        CoUninitialize();
    }
};

HWND ownWindow() {
    auto* const front = GetForegroundWindow();
    DWORD process = 0;
    GetWindowThreadProcessId(front, &process);
    return process == GetCurrentProcessId() ? front : nullptr;
}

void openIn(IFileOpenDialog* dialog, const std::wstring& start) {
    ComPtr<IShellItem> folder;
    if (SUCCEEDED(SHCreateItemFromParsingName(start.c_str(), nullptr, IID_PPV_ARGS(&folder)))) {
        must(dialog->SetFolder(folder.Get()));
    }
}

std::wstring pathOf(IShellItem* item) {
    LPWSTR text = nullptr;
    must(item->GetDisplayName(SIGDN_FILESYSPATH, &text));
    std::wstring copy = text != nullptr ? text : L"";
    CoTaskMemFree(text);
    return copy;
}

}

std::optional<std::wstring> askFolder(const FolderRequest& request) {
    Apartment const apartment;
    ComPtr<IFileOpenDialog> dialog;
    must(CoCreateInstance(CLSID_FileOpenDialog, nullptr, CLSCTX_INPROC_SERVER, IID_PPV_ARGS(&dialog)));
    FILEOPENDIALOGOPTIONS options{};
    must(dialog->GetOptions(&options));
    must(dialog->SetOptions(options | FOS_PICKFOLDERS | FOS_FORCEFILESYSTEM | FOS_PATHMUSTEXIST | FOS_NOCHANGEDIR));
    if (!request.title.empty()) {
        must(dialog->SetTitle(request.title.c_str()));
    }
    if (!request.start.empty()) {
        openIn(dialog.Get(), request.start);
    }
    HRESULT const shown = dialog->Show(ownWindow());
    if (shown == HRESULT_FROM_WIN32(ERROR_CANCELLED)) {
        return std::nullopt;
    }
    must(shown);
    ComPtr<IShellItem> picked;
    must(dialog->GetResult(&picked));
    return pathOf(picked.Get());
}

}
