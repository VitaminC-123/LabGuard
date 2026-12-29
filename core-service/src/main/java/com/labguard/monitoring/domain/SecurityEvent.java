package com.labguard.monitoring.domain;

import java.time.LocalDateTime;

public record SecurityEvent(Long id, String deviceCode, String type, String detail, LocalDateTime createdAt) {}
