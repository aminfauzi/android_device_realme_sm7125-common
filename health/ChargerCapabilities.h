// SPDX-License-Identifier: Apache-2.0
#pragma once

#include <array>
#include <cstdint>
#include <string>

namespace aidl::android::hardware::health::realme {

struct ChargerCapabilities {
    int32_t currentUa = 0;
    int32_t voltageUv = 0;
};

// Read only capabilities from an online power supply. Never combine readings
// from different supplies or substitute battery current/voltage measurements.
template <typename ReadInt>
ChargerCapabilities ReadChargerCapabilities(ReadInt readInt) {
    constexpr std::array<const char*, 3> supplies = {"pc_port", "usb", "ac"};

    ChargerCapabilities best;
    int64_t bestPower = 0;

    for (const char* supply : supplies) {
        const std::string path = std::string("/sys/class/power_supply/") + supply;
        if (readInt(path + "/online").value_or(0) != 1) {
            continue;
        }

        const int32_t current = readInt(path + "/current_max").value_or(0);
        if (current <= 0) {
            continue;
        }

        int32_t voltage = readInt(path + "/voltage_max").value_or(0);
        if (voltage <= 0) {
            voltage = readInt(path + "/voltage_max_design").value_or(0);
        }
        if (voltage <= 0) {
            continue;
        }

        const int64_t power = static_cast<int64_t>(current) * voltage;
        if (power > bestPower) {
            best = {current, voltage};
            bestPower = power;
        }
    }

    return best;
}

}  // namespace aidl::android::hardware::health::realme
