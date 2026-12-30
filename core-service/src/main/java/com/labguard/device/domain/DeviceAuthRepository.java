package com.labguard.device.domain;

import java.time.LocalDateTime;
import java.util.List;

public interface DeviceAuthRepository {
    DeviceCredential findCredential(String code);
    void markOnline(Long id, LocalDateTime seenAt);
    List<Long> findStale(LocalDateTime cutoff);
    int markOffline(LocalDateTime cutoff);
}
