package com.labguard.monitoring.domain;

import java.time.LocalDateTime;
import java.util.List;

public interface AlertRepository {
    int countOpen(Long deviceId, String type);
    void add(Long deviceId, String type, String level, Double value, LocalDateTime at);
    List<Alert> latest();
    int changeStatus(Long id, String from, String to, LocalDateTime resolvedAt);
    List<ThresholdRule> rules();
    ThresholdRule ruleFor(Long deviceId, String metric);
    void saveRule(ThresholdRule rule);
}
