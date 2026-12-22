// SPDX-License-Identifier: Apache-2.0
#pragma once

#include <health-impl/Health.h>

namespace aidl::android::hardware::health {

class HealthRealme final : public Health {
  public:
    using Health::Health;

  protected:
    void UpdateHealthInfo(HealthInfo* info) override;
};

}  // namespace aidl::android::hardware::health
