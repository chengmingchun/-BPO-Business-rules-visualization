package com.bpo.brv.infrastructure.persistence;

import java.math.BigDecimal;

public interface MetricSummaryProjection {
    String getCounterName();

    String getCategory();

    BigDecimal getAvgValue();

    long getSampleCount();
}
