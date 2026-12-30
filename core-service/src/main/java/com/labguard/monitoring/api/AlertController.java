package com.labguard.monitoring.api;

import com.labguard.monitoring.domain.*;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api")
public class AlertController {
    private final AlertRepository alerts;

    public AlertController(AlertRepository alerts) {
        this.alerts = alerts;
    }

    record StatusChange(String status) {}

    @GetMapping("/alerts")
    public List<Alert> list() {
        return alerts.latest();
    }

    /** 状态只能按 NEW → ACKNOWLEDGED → RESOLVED 变化。 */
    @PatchMapping("/alerts/{id}")
    public void change(@PathVariable("id") Long id, @RequestBody StatusChange body) {
        int rows;
        if ("ACKNOWLEDGED".equals(body.status())) {
            rows = alerts.changeStatus(id, "NEW", "ACKNOWLEDGED", null);
        } else if ("RESOLVED".equals(body.status())) {
            rows = alerts.changeStatus(id, "ACKNOWLEDGED", "RESOLVED", LocalDateTime.now());
        } else {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
        if (rows == 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT);
        }
    }

    @GetMapping("/rules")
    public List<ThresholdRule> rules() {
        return alerts.rules();
    }

    @PutMapping("/rules")
    public void save(@RequestBody ThresholdRule rule) {
        if (rule.roomId() == null || rule.minValue() == null || rule.maxValue() == null
                || rule.minValue() >= rule.maxValue()
                || !("temperature".equals(rule.metric()) || "humidity".equals(rule.metric()))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
        try {
            alerts.saveRule(rule);
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT);
        }
    }
}
