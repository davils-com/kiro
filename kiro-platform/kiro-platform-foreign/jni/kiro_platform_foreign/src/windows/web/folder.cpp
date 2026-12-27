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
#include "places.h"

#include <array>
#include <string>
#include <system_error>
#include <utility>

namespace kiro::web {

namespace {

constexpr int LETTERS = 39;
constexpr int MOST_LEFT = 8;
constexpr std::wstring_view PREFIX = L"kiro-web-{";
constexpr std::string_view NOTHING_AHEAD = R"({"net":{"network_prediction_options":2}})";

std::wstring unique() {
    GUID id{};
    must(CoCreateGuid(&id));
    std::array<wchar_t, LETTERS> written{};
    if (StringFromGUID2(id, written.data(), LETTERS) == 0) {
        throw Broken(E_UNEXPECTED);
    }
    return written.data();
}

std::error_code last() {
    return {static_cast<int>(GetLastError()), std::system_category()};
}

struct Opening {
    DWORD access;
    DWORD disposition;
    DWORD flags;
};

Handle opened(const std::filesystem::path& name, const Opening& how, std::error_code& problem) {
    void* const file = CreateFileW(name.c_str(), how.access, 0, nullptr, how.disposition, how.flags, nullptr);
    if (file == INVALID_HANDLE_VALUE) {
        problem = last();
        return {};
    }
    return Handle(file);
}

Handle locked(const std::filesystem::path& place, DWORD disposition, std::error_code& problem) {
    std::filesystem::path name = place;
    name += L".lock";
    DWORD const flags = FILE_ATTRIBUTE_TEMPORARY | FILE_FLAG_DELETE_ON_CLOSE;
    return opened(name, {.access = DELETE, .disposition = disposition, .flags = flags}, problem);
}

void check(const std::error_code& problem) {
    if (problem) {
        throw Broken(HRESULT_FROM_WIN32(static_cast<DWORD>(problem.value())));
    }
}

void erase(const std::filesystem::path& place) {
    std::error_code problem;
    std::filesystem::remove_all(place, problem);
}

void write(const std::filesystem::path& name) {
    std::error_code problem;
    Opening const fresh{.access = GENERIC_WRITE, .disposition = CREATE_NEW, .flags = FILE_ATTRIBUTE_NORMAL};
    Handle const file = opened(name, fresh, problem);
    check(problem);
    DWORD count = 0;
    if (WriteFile(file.get(), NOTHING_AHEAD.data(), static_cast<DWORD>(NOTHING_AHEAD.size()), &count, nullptr) ==
        FALSE) {
        check(last());
    }
}

void publish(const std::filesystem::path& draft, const std::filesystem::path& settings) {
    if (MoveFileExW(draft.c_str(), settings.c_str(), 0) != FALSE) {
        return;
    }
    std::error_code const problem = last();
    bool const isThere = problem.value() == ERROR_ALREADY_EXISTS || problem.value() == ERROR_FILE_EXISTS;
    check(isThere ? std::error_code() : problem);
}

void prepare(const std::filesystem::path& place) {
    std::filesystem::path const profile = place / L"EBWebView" / L"Default";
    std::filesystem::path const settings = profile / L"Preferences";
    std::error_code problem;
    std::filesystem::create_directories(profile, problem);
    check(problem);
    if (std::filesystem::exists(settings, problem)) {
        return;
    }
    std::filesystem::path const draft = profile / (L"Preferences-" + unique());
    try {
        write(draft);
        publish(draft, settings);
    } catch (...) {
        erase(draft);
        throw;
    }
    erase(draft);
}

bool isLeft(const std::filesystem::directory_entry& entry) {
    std::error_code problem;
    bool const isFolder = entry.symlink_status(problem).type() == std::filesystem::file_type::directory;
    return isFolder && entry.path().filename().wstring().starts_with(PREFIX);
}

void sweep(const std::filesystem::path& root) {
    std::error_code problem;
    int left = MOST_LEFT;
    std::filesystem::directory_iterator const end;
    for (std::filesystem::directory_iterator entry(root, problem); !problem && entry != end && left > 0;
         entry.increment(problem)) {
        if (!isLeft(*entry)) {
            continue;
        }
        std::error_code taken;
        if (Handle const lock = locked(entry->path(), OPEN_ALWAYS, taken)) {
            erase(entry->path());
            left -= 1;
        }
    }
}

}

Folder::Folder(std::string_view stored) {
    if (stored.empty()) {
        create();
    } else {
        place = std::filesystem::path(toWide(stored));
    }
    prepare(place);
    Places::all().enter(place);
    isOpen = true;
}

void Folder::create() {
    std::error_code problem;
    std::filesystem::path const root = std::filesystem::temp_directory_path(problem);
    check(problem);
    sweep(root);
    place = root / (L"kiro-web-" + unique());
    lock = locked(place, CREATE_NEW, problem);
    check(problem);
    bool const isMade = std::filesystem::create_directory(place, problem);
    check(problem);
    if (!isMade) {
        throw Broken(E_ACCESSDENIED);
    }
}

const std::filesystem::path& Folder::path() const {
    return place;
}

bool Folder::isTemporary() const {
    return lock != nullptr;
}

bool Folder::isShared() const {
    return !isOpen && Places::all().has(place);
}

void Folder::leave() {
    if (std::exchange(isOpen, false)) {
        Places::all().leave(place);
    }
}

void Folder::remove() const {
    if (isTemporary()) {
        erase(place);
    }
}

}
