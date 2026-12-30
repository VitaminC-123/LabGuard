package com.labguard.monitoring.domain;

import java.time.LocalDateTime;

public record Alert(Long id, Long deviceId, String deviceCode, String type, String level, String status,
                    Double value, LocalDateTime createdAt, LocalDateTime resolvedAt) {}
