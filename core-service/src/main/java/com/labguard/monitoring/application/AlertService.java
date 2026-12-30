package com.labguard.monitoring.application;

import com.labguard.monitoring.domain.AlertRepository;
import com.labguard.monitoring.domain.ThresholdRule;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayDeque;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Service;

/** 告警规则。计数器保存在内存中，服务重启后重新计数。 */
@Service
public class AlertService {
    private final AlertRepository alerts;
    private final Map<Long, Integer> violations = new ConcurrentHashMap<>();
    private final Map<Long, LocalDateTime> doorOpenSince = new ConcurrentHashMap<>();
    private final Map<Long, ArrayDeque<LocalDateTime>> recent = new ConcurrentHashMap<>();

    public AlertService(AlertRepository alerts) {
        this.alerts = alerts;
    }

    /** 10 秒内超过 10 条消息视为异常发送。 */
    public void checkRate(Long deviceId) {
        var now = LocalDateTime.now();
        var times = recent.computeIfAbsent(deviceId, k -> new ArrayDeque<>());
        times.addLast(now);
        while (times.peekFirst().isBefore(now.minusSeconds(10))) {
            times.removeFirst();
        }
        if (times.size() > 10) {
            times.removeFirst();
            raise(deviceId, "FLOOD", "CRITICAL", null);
        }
    }

    public void evaluate(Long deviceId, String metric, double value) {
        if (metric.equals("door")) {
            if (value == 0) {
                doorOpenSince.remove(deviceId);
                return;
            }
            var since = doorOpenSince.computeIfAbsent(deviceId, k -> LocalDateTime.now());
            if (Duration.between(since, LocalDateTime.now()).toSeconds() >= 60) {
                raise(deviceId, "DOOR_OPEN", "WARNING", value);
            }
            return;
        }
        ThresholdRule rule = alerts.ruleFor(deviceId, metric);
        if (rule == null || !rule.isViolatedBy(value)) {
            violations.remove(deviceId);
            return;
        }
        // 连续 3 次超出阈值才告警
        if (violations.merge(deviceId, 1, Integer::sum) >= 3) {
            raise(deviceId, "THRESHOLD", "WARNING", value);
        }
    }

    /** 同一设备同一类型只保留一条未关闭的告警。 */
    public void raise(Long deviceId, String type, String level, Double value) {
        if (alerts.countOpen(deviceId, type) == 0) {
            alerts.add(deviceId, type, level, value, LocalDateTime.now());
        }
    }
}
