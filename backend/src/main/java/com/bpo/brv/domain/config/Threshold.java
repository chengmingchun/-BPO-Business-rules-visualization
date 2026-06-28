package com.bpo.brv.domain.config;

import java.math.BigDecimal;

public record Threshold(BigDecimal min, BigDecimal max) {
    public boolean isValidRange() {
        return min == null || max == null || min.compareTo(max) <= 0;
    }
}
