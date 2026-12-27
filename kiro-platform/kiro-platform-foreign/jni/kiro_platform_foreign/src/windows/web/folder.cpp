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
#include <fstream>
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

Handle locked(const std::filesystem::path& place, DWORD disposition) {
    std::filesystem::path name = place;
    name += L".lock";
    DWORD const flags = FILE_ATTRIBUTE_TEMPORARY | FILE_FLAG_DELETE_ON_CLOSE;
    void* const lock = CreateFileW(name.c_str(), DELETE, 0, nullptr, disposition, flags, nullptr);
    return Handle(lock == INVALID_HANDLE_VALUE ? nullptr : lock);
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

void prepare(const std::filesystem::path& place) {
    std::filesystem::path const profile = place / L"EBWebView" / L"Default";
    std::filesystem::path const settings = profile / L"Preferences";
    std::error_code problem;
    std::filesystem::create_directories(profile, problem);
    check(problem);
    if (std::filesystem::exists(settings, problem)) {
        return;
    }
    std::filesystem::path const draft = profile / L"Preferences.kiro";
    std::ofstream file(draft, std::ios::binary | std::ios::trunc);
    file << NOTHING_AHEAD;
    file.close();
    if (file.fail()) {
        throw Broken(E_ACCESSDENIED);
    }
    std::filesystem::rename(draft, settings, problem);
    check(problem);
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
        if (Handle const lock = locked(entry->path(), OPEN_ALWAYS)) {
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
    lock = locked(place, CREATE_NEW);
    bool const isMade = lock && std::filesystem::create_directory(place, problem);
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
