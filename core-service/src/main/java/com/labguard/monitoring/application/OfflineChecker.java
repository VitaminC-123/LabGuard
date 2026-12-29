package com.labguard.monitoring.application;

import com.labguard.device.domain.DeviceAuthRepository;
import java.time.LocalDateTime;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;

/** Khong co du lieu qua 30 giay thi chuyen thiet bi sang OFFLINE. */
@Configuration
@EnableScheduling
public class OfflineChecker {
    private final DeviceAuthRepository devices;

    public OfflineChecker(DeviceAuthRepository devices) {
        this.devices = devices;
    }

    @Scheduled(fixedDelay = 10_000)
    public void check() {
        devices.markOffline(LocalDateTime.now().minusSeconds(30));
    }
}
