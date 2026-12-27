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
#include "content.h"
#include "folder.h"
#include "line.h"
#include "navigation.h"
#include "prompts.h"
#include "window.h"

#include <WebView2.h>
#include <memory>
#include <optional>
#include <string>
#include <unordered_map>
#include <utility>
#include <vector>

namespace kiro::web {

class Browser {
public:
    explicit Browser(Line& line);

    [[nodiscard]] bool run(Reader& reader);
    void close();
    [[nodiscard]] bool isGone() const;
    void clean();

private:
    using Key = std::pair<std::uint32_t, std::uint32_t>;

    using Action = void (Browser::*)(Reader& reader);

    [[nodiscard]] static const std::unordered_map<Command, Action>& actions();

    void open(Reader& reader);
    void load(Reader& reader);
    void reload(Reader& reader);
    void stop(Reader& reader);
    void move(Reader& reader);
    void zoom(Reader& reader);
    void print(Reader& reader);
    void send(Reader& reader);
    void evaluate(Reader& reader);
    void find(Reader& reader);
    void focus(Reader& reader);
    void decided(Reader& reader);
    void answered(Reader& reader);
    void served(Reader& reader);
    void granted(Reader& reader);
    void attach(Reader& reader);
    void place(Reader& reader);
    void keep(Reader& reader);

    template <class Interface, class Function> [[nodiscard]] ComPtr<Interface> awaited(Function function);

    void create(const std::wstring& arguments, const std::filesystem::path& place);
    void onEnvironment(HRESULT result, ICoreWebView2Environment* created);
    void onController(HRESULT result, ICoreWebView2Controller* created);
    void onScript(HRESULT result);
    void configure(ICoreWebView2* page) const;
    void connect();
    void onChange();
    void onWatch(HRESULT result);
    void onKey(ICoreWebView2AcceleratorKeyPressedEventArgs* args);
    void fail(HRESULT result);

    Line& line;
    Content content;
    Navigation navigation;
    Prompts prompts;
    std::unique_ptr<Window> window;
    std::optional<Folder> folder;
    ComPtr<ICoreWebView2Environment> environment;
    ComPtr<ICoreWebView2Controller> controller;
    ComPtr<ICoreWebView2> view;
    std::wstring script;
    std::vector<Key> kept;
    std::uint32_t flags = 0;
    int awaiting = 0;
    bool isReady = false;
    bool isClosed = false;
    bool isRunning = false;
};

}
