package com.labguard.monitoring.application;

import com.labguard.device.domain.DeviceAuthRepository;
import java.time.LocalDateTime;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;

/** 超过 30 秒没有数据，则将设备标记为离线。 */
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
