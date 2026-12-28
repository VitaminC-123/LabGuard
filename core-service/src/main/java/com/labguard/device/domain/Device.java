package com.labguard.device.domain;

import java.time.LocalDateTime;

public record Device(Long id, Long roomId, String code, String type,
                     String status, LocalDateTime lastSeenAt) {}
