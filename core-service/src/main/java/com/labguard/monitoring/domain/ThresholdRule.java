package com.labguard.monitoring.domain;

public record ThresholdRule(Long roomId, String metric, Double minValue, Double maxValue) {
    public boolean isViolatedBy(double value) {
        return value < minValue || value > maxValue;
    }
}
