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
#include <string>

namespace kiro::web {

class Content {
public:
    explicit Content(Line& line);

    void connect(ICoreWebView2Environment* creator, ICoreWebView2* page);
    [[nodiscard]] bool decided(std::uint32_t id, bool isAllowed);
    void served(Reader& reader);
    void send(std::string_view script);
    void evaluate(std::uint32_t id, std::string_view request);
    void find(std::uint32_t id, std::string_view script);
    void clear();

private:
    struct Request {
        ComPtr<ICoreWebView2WebResourceRequestedEventArgs> args;
        ComPtr<ICoreWebView2Deferral> deferral;
    };

    void onRequest(ICoreWebView2WebResourceRequestedEventArgs* args);
    void ask(ICoreWebView2WebResourceRequestedEventArgs* args, Request& request);
    void onMessage(ICoreWebView2WebMessageReceivedEventArgs* args);
    void answer(const Request& request, int status, IStream* body, const std::wstring& headers);
    void refuse(const Request& request);

    Line& line;
    ComPtr<ICoreWebView2Environment> environment;
    ComPtr<ICoreWebView2> view;
    Pending<Request> decisions;
    Pending<Request> wanted;
};

}
