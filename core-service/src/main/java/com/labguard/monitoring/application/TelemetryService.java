package com.labguard.monitoring.application;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.labguard.device.application.TokenGenerator;
import com.labguard.device.domain.DeviceAuthRepository;
import com.labguard.device.domain.DeviceCredential;
import com.labguard.monitoring.domain.MonitoringRepository;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.util.Locale;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class TelemetryService {
    private static final Logger log = LoggerFactory.getLogger(TelemetryService.class);

    private final DeviceAuthRepository devices;
    private final MonitoringRepository monitoring;
    private final ObjectMapper json;
    private final AlertService alerts;

    public TelemetryService(DeviceAuthRepository devices, MonitoringRepository monitoring,
                            ObjectMapper json, AlertService alerts) {
        this.alerts = alerts;
        this.devices = devices;
        this.monitoring = monitoring;
        this.json = json;
    }

    public void handle(String code, byte[] payload) {
        JsonNode msg;
        try {
            msg = json.readTree(payload);
        } catch (IOException e) {
            reject(code, "BAD_MESSAGE", "Payload is not JSON");
            return;
        }

        DeviceCredential device = devices.findCredential(code);
        if (device == null) {
            reject(code, "UNKNOWN_DEVICE", "Device is not registered");
            return;
        }
        if (!sameHash(TokenGenerator.hash(msg.path("token").asText()), device.tokenHash())) {
            reject(code, "BAD_TOKEN", "Wrong token");
            return;
        }

        alerts.checkRate(device.id());

        String metric = msg.path("metric").asText();
        JsonNode value = msg.path("value");
        if (!metric.equals(device.type().toLowerCase(Locale.ROOT)) || !value.isNumber()) {
            reject(code, "BAD_MESSAGE", "Wrong metric or value");
            return;
        }
        if (!inRange(metric, value.asDouble())) {
            reject(code, "INVALID_VALUE", metric + " = " + value.asText());
            return;
        }

        LocalDateTime now = LocalDateTime.now();
        monitoring.addReading(device.id(), metric, value.asDouble(), now);
        devices.markOnline(device.id(), now);
        alerts.evaluate(device.id(), metric, value.asDouble());
        log.info("Reading {} {} = {}", code, metric, value.asDouble());
    }

    private boolean inRange(String metric, double v) {
        return switch (metric) {
            case "temperature" -> v >= -40 && v <= 85;
            case "humidity" -> v >= 0 && v <= 100;
            case "door" -> v == 0 || v == 1;
            default -> false;
        };
    }

    private boolean sameHash(String a, String b) {
        return MessageDigest.isEqual(a.getBytes(StandardCharsets.US_ASCII), b.getBytes(StandardCharsets.US_ASCII));
    }

    private void reject(String code, String type, String detail) {
        String safeCode = code.length() > 50 ? code.substring(0, 50) : code;
        String safeDetail = detail.length() > 255 ? detail.substring(0, 255) : detail;
        monitoring.addSecurityEvent(safeCode, type, safeDetail, LocalDateTime.now());
        log.warn("Rejected {}: {}", safeCode, type);
    }
}
