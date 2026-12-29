package com.labguard.monitoring.domain;

import java.time.LocalDateTime;

public record Reading(Long id, Long deviceId, String metric, Double value, LocalDateTime recordedAt) {}
