package com.bpo.brv.api;

import com.bpo.brv.application.BusinessRulesFacade;
import com.bpo.brv.application.ImportResult;
import com.bpo.brv.domain.check.ConfigIssue;
import com.bpo.brv.domain.config.ParsedNetworkElement;
import com.bpo.brv.domain.metric.MetricRecord;
import com.bpo.brv.infrastructure.persistence.MetricRecordRepository;
import com.bpo.brv.infrastructure.persistence.MetricSummaryProjection;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/api")
public class BusinessRulesController {
    private final BusinessRulesFacade facade;
    private final MetricRecordRepository metricRecordRepository;

    public BusinessRulesController(BusinessRulesFacade facade, MetricRecordRepository metricRecordRepository) {
        this.facade = facade;
        this.metricRecordRepository = metricRecordRepository;
    }

    @PostMapping("/demo/import")
    public ImportResult importDemo() {
        return facade.importDemoConfig();
    }

    @GetMapping("/config/preview")
    public List<ParsedNetworkElement> previewConfig() {
        return facade.previewConfig();
    }

    @GetMapping("/checks")
    public List<ConfigIssue> checks() {
        return facade.inspectDemoConfig();
    }

    @GetMapping("/metrics/summary")
    public List<MetricSummaryDto> metricSummary() {
        return metricRecordRepository.summarize().stream()
                .map(MetricSummaryDto::from)
                .toList();
    }

    @GetMapping("/metrics/trend")
    public List<MetricTrendDto> metricTrend() {
        return metricRecordRepository.findTop200ByOrderByCdrTimeAsc().stream()
                .map(MetricTrendDto::from)
                .toList();
    }

    public record MetricSummaryDto(String counterName, String category, BigDecimal avgValue, long sampleCount) {
        static MetricSummaryDto from(MetricSummaryProjection projection) {
            return new MetricSummaryDto(projection.getCounterName(), projection.getCategory(), projection.getAvgValue(), projection.getSampleCount());
        }
    }

    public record MetricTrendDto(String neId, String counterName, BigDecimal counterValue, LocalDateTime cdrTime, String category) {
        static MetricTrendDto from(MetricRecord record) {
            return new MetricTrendDto(record.getNeId(), record.getCounterName(), record.getCounterValue(), record.getCdrTime(), record.getCategory());
        }
    }
}
