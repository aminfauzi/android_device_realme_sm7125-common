// SPDX-License-Identifier: Apache-2.0
#include "HealthRealme.h"

#include <android-base/file.h>
#include <android-base/parseint.h>
#include <android-base/strings.h>

#include <cstdint>
#include <optional>
#include <string>

#include "ChargerCapabilities.h"

namespace aidl::android::hardware::health {
namespace {

std::optional<int32_t> ReadInt(const std::string& path) {
    std::string text;
    int32_t value = 0;
    if (!::android::base::ReadFileToString(path, &text) ||
        !::android::base::ParseInt(::android::base::Trim(text), &value)) {
        return std::nullopt;
    }
    return value;
}

}  // namespace

void HealthRealme::UpdateHealthInfo(HealthInfo* info) {
    Health::UpdateHealthInfo(info);

    // The shared framework may substitute instantaneous battery measurements
    // for charger limits. Explicitly restore the AIDL capability semantics.
    // A zero pair means no online supply exposes a usable capability pair.
    info->maxChargingCurrentMicroamps = 0;
    info->maxChargingVoltageMicrovolts = 0;
    if (!info->chargerAcOnline && !info->chargerUsbOnline &&
        !info->chargerWirelessOnline && !info->chargerDockOnline) {
        return;
    }

    const auto capabilities = realme::ReadChargerCapabilities(ReadInt);
    info->maxChargingCurrentMicroamps = capabilities.currentUa;
    info->maxChargingVoltageMicrovolts = capabilities.voltageUv;
}

}  // namespace aidl::android::hardware::health
