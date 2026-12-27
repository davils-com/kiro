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

#include "endpoints.h"

#include "base/variant.h"

#include <functiondiscoverykeys_devpkey.h>
#include <propsys.h>
#include <propvarutil.h>

namespace kiro::sound {

namespace {

constexpr HRESULT NOTHING = HRESULT_FROM_WIN32(ERROR_NOT_FOUND);

ComPtr<IMMDeviceEnumerator> finder() {
    prepare();
    ComPtr<IMMDeviceEnumerator> found;
    must(CoCreateInstance(__uuidof(MMDeviceEnumerator), nullptr, CLSCTX_ALL, IID_PPV_ARGS(&found)));
    return found;
}

std::wstring nameOf(IMMDevice* device) {
    ComPtr<IPropertyStore> properties;
    must(device->OpenPropertyStore(STGM_READ, &properties));
    Variant value;
    must(properties->GetValue(PKEY_Device_FriendlyName, &value.get()));
    LPWSTR text = nullptr;
    if (FAILED(PropVariantToStringAlloc(value.get(), &text))) {
        return {};
    }
    std::wstring name = text;
    CoTaskMemFree(text);
    return name;
}

}

std::vector<Endpoint> endpoints() {
    ComPtr<IMMDeviceCollection> all;
    must(finder()->EnumAudioEndpoints(eRender, DEVICE_STATE_ACTIVE, &all));
    UINT count = 0;
    must(all->GetCount(&count));
    std::vector<Endpoint> found;
    found.reserve(count);
    for (UINT index = 0; index < count; index++) {
        ComPtr<IMMDevice> device;
        must(all->Item(index, &device));
        found.push_back({.id = wideOf(device.Get(), &IMMDevice::GetId), .name = nameOf(device.Get())});
    }
    return found;
}

std::optional<std::wstring> usualEndpoint() {
    ComPtr<IMMDevice> device;
    HRESULT const result = finder()->GetDefaultAudioEndpoint(eRender, eMultimedia, &device);
    if (result == NOTHING) {
        return std::nullopt;
    }
    must(result);
    return wideOf(device.Get(), &IMMDevice::GetId);
}

ComPtr<IMMDevice> endpointOf(const std::optional<std::wstring>& id) {
    ComPtr<IMMDevice> device;
    must(id ? finder()->GetDevice(id->c_str(), &device)
            : finder()->GetDefaultAudioEndpoint(eRender, eMultimedia, &device));
    return device;
}

}
