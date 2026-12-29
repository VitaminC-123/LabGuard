package com.labguard.monitoring.api;

import com.labguard.monitoring.domain.*;
import java.util.List;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class MonitoringController {
    private final MonitoringRepository monitoring;

    public MonitoringController(MonitoringRepository monitoring) {
        this.monitoring = monitoring;
    }

    @GetMapping("/readings")
    public List<Reading> readings(@RequestParam("deviceId") Long deviceId,
                                  @RequestParam(name = "limit", defaultValue = "50") int limit) {
        return monitoring.latestReadings(deviceId, Math.max(1, Math.min(limit, 500)));
    }

    @GetMapping("/security-events")
    public List<SecurityEvent> securityEvents() {
        return monitoring.latestSecurityEvents();
    }
}
