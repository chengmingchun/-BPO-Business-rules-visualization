package com.bpo.brv.domain.metric;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;

@Entity
@Table(name = "metric_record")
public class MetricRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String neId;
    private String vendor;
    private String region;
    private String elementType;
    private String category;
    private String counterName;
    private BigDecimal counterValue;
    private LocalDateTime cdrTime;
    private Instant createdAt;

    protected MetricRecord() {
    }

    public MetricRecord(String neId, String vendor, String region, String elementType, String category,
                        String counterName, BigDecimal counterValue, LocalDateTime cdrTime) {
        this.neId = neId;
        this.vendor = vendor;
        this.region = region;
        this.elementType = elementType;
        this.category = category;
        this.counterName = counterName;
        this.counterValue = counterValue;
        this.cdrTime = cdrTime;
        this.createdAt = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public String getNeId() {
        return neId;
    }

    public String getVendor() {
        return vendor;
    }

    public String getRegion() {
        return region;
    }

    public String getElementType() {
        return elementType;
    }

    public String getCategory() {
        return category;
    }

    public String getCounterName() {
        return counterName;
    }

    public BigDecimal getCounterValue() {
        return counterValue;
    }

    public LocalDateTime getCdrTime() {
        return cdrTime;
    }
}
