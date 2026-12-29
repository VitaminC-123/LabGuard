package com.labguard.device.domain;

import java.time.LocalDateTime;

public interface DeviceAuthRepository {
    DeviceCredential findCredential(String code);
    void markOnline(Long id, LocalDateTime seenAt);
    int markOffline(LocalDateTime cutoff);
}
