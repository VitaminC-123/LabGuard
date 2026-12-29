package com.labguard.monitoring.domain;

import java.time.LocalDateTime;
import java.util.List;

public interface MonitoringRepository {
    void addReading(Long deviceId, String metric, double value, LocalDateTime at);
    List<Reading> latestReadings(Long deviceId, int limit);
    void addSecurityEvent(String deviceCode, String type, String detail, LocalDateTime at);
    List<SecurityEvent> latestSecurityEvents();
}
