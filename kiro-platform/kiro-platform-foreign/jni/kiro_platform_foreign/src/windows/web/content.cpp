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

#include "content.h"

#include <algorithm>
#include <limits>
#include <shlwapi.h>

namespace kiro::web {

namespace {

constexpr int FOUND = 200;
constexpr int FORBIDDEN = 403;
constexpr int MISSING = 404;
constexpr std::size_t LONGEST_ESCAPE = 6;
constexpr std::size_t QUOTES = 2;
constexpr std::size_t SECRET = 32;
constexpr std::size_t ENVELOPE = 1'024;
constexpr std::size_t LONGEST_WRITTEN = LONGEST_ESCAPE * 1'048'576;
constexpr std::size_t LONGEST_CALL = LONGEST_WRITTEN + SECRET + QUOTES;
constexpr std::size_t LONGEST_ANSWER = LONGEST_WRITTEN + ENVELOPE;
constexpr std::string_view OWN = "kiro://";

bool isPlain(char letter) {
    return (letter >= ' ' && letter <= '~') || letter == '\r' || letter == '\n';
}

const wchar_t* reasonOf(int status) {
    if (status == FOUND) {
        return L"OK";
    }
    return status == MISSING ? L"Not Found" : L"Forbidden";
}

ComPtr<IStream> streamOf(std::span<const std::byte> bytes) {
    ComPtr<IStream> stream;
    auto const* const start = reinterpret_cast<const BYTE*>(bytes.data());
    stream.Attach(SHCreateMemStream(start, static_cast<UINT>(bytes.size())));
    if (!stream) {
        throw Broken(E_OUTOFMEMORY);
    }
    return stream;
}

}

Content::Content(Line& line) : line(line) {}

void Content::connect(ICoreWebView2Environment* creator, ICoreWebView2* page) {
    environment = creator;
    view = page;
    must(as<ICoreWebView2_22>(view)->AddWebResourceRequestedFilterWithRequestSourceKinds(
        L"*", COREWEBVIEW2_WEB_RESOURCE_CONTEXT_ALL, COREWEBVIEW2_WEB_RESOURCE_REQUEST_SOURCE_KINDS_ALL));
    listen<ICoreWebView2WebResourceRequestedEventHandler>(
        page, &ICoreWebView2::add_WebResourceRequested,
        [this](ICoreWebView2*, ICoreWebView2WebResourceRequestedEventArgs* args) { onRequest(args); });
    listen<ICoreWebView2WebMessageReceivedEventHandler>(
        page, &ICoreWebView2::add_WebMessageReceived,
        [this](ICoreWebView2*, ICoreWebView2WebMessageReceivedEventArgs* args) { onMessage(args); });
}

void Content::answer(const Request& request, int status, IStream* body, const std::wstring& headers) {
    ComPtr<ICoreWebView2WebResourceResponse> response;
    must(environment->CreateWebResourceResponse(body, status, reasonOf(status), headers.c_str(), &response));
    must(request.args->put_Response(response.Get()));
}

void Content::refuse(const Request& request) {
    try {
        answer(request, FORBIDDEN, nullptr, L"Cache-Control: no-store");
    } catch (...) {
        line.end();
        throw;
    }
}

void Content::onRequest(ICoreWebView2WebResourceRequestedEventArgs* args) {
    Request request{.args = args, .deferral = nullptr};
    try {
        ask(args, request);
    } catch (...) {
        refuse(request);
        if (request.deferral) {
            request.deferral->Complete();
        }
    }
}

void Content::ask(ICoreWebView2WebResourceRequestedEventArgs* args, Request& request) {
    ComPtr<ICoreWebView2WebResourceRequest> asked;
    must(args->get_Request(&asked));
    std::string const address = narrowOf(asked.Get(), &ICoreWebView2WebResourceRequest::get_Uri);
    COREWEBVIEW2_WEB_RESOURCE_CONTEXT context = COREWEBVIEW2_WEB_RESOURCE_CONTEXT_ALL;
    must(args->get_ResourceContext(&context));
    must(args->GetDeferral(&request.deferral));
    std::uint32_t const id = line.next();
    bool const isOwn = address.starts_with(OWN);
    if (!(isOwn ? wanted : decisions).keep(id, request)) {
        throw Broken(E_OUTOFMEMORY);
    }
    if (isOwn) {
        line.tell(Writer(Event::Wanted).number(id).words(address));
        return;
    }
    bool const isDocument = context == COREWEBVIEW2_WEB_RESOURCE_CONTEXT_DOCUMENT;
    line.ask(id, isDocument ? Stage::Frame : Stage::Resource, 0, address);
}

bool Content::decided(std::uint32_t id, bool isAllowed) {
    auto const request = decisions.take(id);
    if (!request) {
        return false;
    }
    if (!isAllowed) {
        refuse(*request);
    }
    must(request->deferral->Complete());
    return true;
}

void Content::served(Reader& reader) {
    auto const request = wanted.take(reader.number());
    bool const isFound = reader.flag();
    std::string_view const headers = reader.text();
    auto const bytes = reader.bytes();
    if (!request) {
        return;
    }
    try {
        if (!reader.isDone() || !std::ranges::all_of(headers, isPlain)) {
            throw Broken(E_INVALIDARG);
        }
        answer(*request, isFound ? FOUND : MISSING, streamOf(bytes).Get(), toWide(headers));
    } catch (...) {
        refuse(*request);
    }
    must(request->deferral->Complete());
}

void Content::onMessage(ICoreWebView2WebMessageReceivedEventArgs* args) {
    std::wstring const text = wideOf(args, &ICoreWebView2WebMessageReceivedEventArgs::TryGetWebMessageAsString);
    std::string const source = narrowOf(args, &ICoreWebView2WebMessageReceivedEventArgs::get_Source);
    if (text.size() <= LONGEST_CALL) {
        line.tell(Writer(Event::Called).words(source).text(toNarrow(text)));
    }
}

void Content::send(std::string_view script) {
    must(view->ExecuteScript(toWide(script).c_str(), nullptr));
}

void Content::evaluate(std::uint32_t id, std::string_view request) {
    auto const done =
        handle<ICoreWebView2CallDevToolsProtocolMethodCompletedHandler>([this, id](HRESULT result, LPCWSTR written) {
            std::string const text = toNarrow(written != nullptr ? written : L"");
            bool const isGood = SUCCEEDED(result) && text.size() <= LONGEST_ANSWER;
            line.tell(Writer(Event::Evaluated).number(id).flag(isGood).text(isGood ? text : ""));
        });
    if (FAILED(view->CallDevToolsProtocolMethod(L"Runtime.evaluate", toWide(request).c_str(), done.Get()))) {
        line.tell(Writer(Event::Evaluated).number(id).flag(false).text(""));
    }
}

void Content::find(std::uint32_t id, std::string_view script) {
    auto const done = handle<ICoreWebView2ExecuteScriptCompletedHandler>([this, id](HRESULT result, LPCWSTR written) {
        bool const isFound = SUCCEEDED(result) && written != nullptr && std::wstring_view(written) == L"true";
        line.tell(Writer(Event::Searched).number(id).flag(isFound));
    });
    if (FAILED(view->ExecuteScript(toWide(script).c_str(), done.Get()))) {
        line.tell(Writer(Event::Searched).number(id).flag(false));
    }
}

void Content::clear() {
    decisions.clear();
    wanted.clear();
    view.Reset();
    environment.Reset();
}

}
