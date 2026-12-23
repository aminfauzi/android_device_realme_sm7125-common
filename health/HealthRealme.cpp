// SPDX-License-Identifier: Apache-2.0
#include "HealthRealme.h"

#include <android-base/file.h>
#include <android-base/parseint.h>
#include <android-base/strings.h>

#include <cstdint>
#include <limits>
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

// Oplus exposes signed mA with negative current indicating net charging.
std::optional<int32_t> NormalizeBatteryCurrent(int32_t currentMa) {
    const int64_t currentUa = -1000LL * currentMa;
    if (currentUa < std::numeric_limits<int32_t>::min() ||
        currentUa > std::numeric_limits<int32_t>::max()) {
        return std::nullopt;
    }
    return static_cast<int32_t>(currentUa);
}

}  // namespace

ndk::ScopedAStatus HealthRealme::getCurrentNowMicroamps(int32_t* out) {
    auto status = Health::getCurrentNowMicroamps(out);
    if (!status.isOk()) {
        return status;
    }

    const auto current = NormalizeBatteryCurrent(*out);
    if (!current.has_value()) {
        *out = 0;
        return ndk::ScopedAStatus::fromServiceSpecificError(IHealth::STATUS_UNKNOWN);
    }
    *out = *current;
    return status;
}

void HealthRealme::UpdateHealthInfo(HealthInfo* info) {
    Health::UpdateHealthInfo(info);

    info->batteryCurrentMicroamps =
            NormalizeBatteryCurrent(info->batteryCurrentMicroamps).value_or(0);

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

    // Compatibility workaround for ROMs displaying charger capability
    // as live lockscreen charging power during Oplus VOOC sessions.
    // Does not modify hardware charging limits.
    if ((info->chargerAcOnline || info->chargerUsbOnline) &&
        info->batteryStatus == BatteryStatus::CHARGING &&
        capabilities.currentUa == 50000 &&
        ReadInt("/sys/class/power_supply/battery/voocchg_ing")
                .value_or(0) == 1 &&
        info->batteryCurrentMicroamps > capabilities.currentUa &&
        info->batteryVoltageMillivolts > 0 &&
        info->batteryVoltageMillivolts <=
                std::numeric_limits<int32_t>::max() / 1000) {
        info->maxChargingCurrentMicroamps =
                info->batteryCurrentMicroamps;
        info->maxChargingVoltageMicrovolts =
                info->batteryVoltageMillivolts * 1000;
    }
}

}  // namespace aidl::android::hardware::health
