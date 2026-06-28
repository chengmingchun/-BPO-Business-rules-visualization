package com.bpo.brv.infrastructure.dac;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

public record DacCdr(
        String neId,
        String sourceTable,
        LocalDateTime cdrTime,
        Map<String, BigDecimal> counters
) {
}
