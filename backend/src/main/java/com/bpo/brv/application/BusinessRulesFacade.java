package com.bpo.brv.application;

import com.bpo.brv.domain.check.ConfigCheck;
import com.bpo.brv.domain.check.ConfigIssue;
import com.bpo.brv.domain.check.IssueSeverity;
import com.bpo.brv.domain.config.NetworkElementConfigParser;
import com.bpo.brv.domain.config.ParsedNetworkElement;
import com.bpo.brv.domain.metric.MetricRecord;
import com.bpo.brv.infrastructure.dac.DacCdrGateway;
import com.bpo.brv.infrastructure.persistence.MetricRecordRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

@Service
public class BusinessRulesFacade {
    private final Resource configSample;
    private final NetworkElementConfigParser parser;
    private final List<ConfigCheck> checks;
    private final DacCdrGateway dacCdrGateway;
    private final MetricRecordRepository metricRecordRepository;

    public BusinessRulesFacade(@Value("${app.config-sample}") Resource configSample,
                               NetworkElementConfigParser parser,
                               List<ConfigCheck> checks,
                               DacCdrGateway dacCdrGateway,
                               MetricRecordRepository metricRecordRepository) {
        this.configSample = configSample;
        this.parser = parser;
        this.checks = checks;
        this.dacCdrGateway = dacCdrGateway;
        this.metricRecordRepository = metricRecordRepository;
    }

    @Transactional
    public ImportResult importDemoConfig() {
        try {
            List<ParsedNetworkElement> elements = parseSample();
            List<ConfigIssue> issues = inspect(elements);
            metricRecordRepository.deleteAllInBatch();
            List<MetricRecord> records = materializeMetrics(elements, issues);
            metricRecordRepository.saveAll(records);
            return new ImportResult(elements.size(), records.size(), issues);
        } catch (Exception ex) {
            throw new IllegalStateException("Demo import failed", ex);
        }
    }

    public List<ParsedNetworkElement> previewConfig() {
        try {
            return parseSample();
        } catch (Exception ex) {
            throw new IllegalStateException("Config preview failed", ex);
        }
    }

    public List<ConfigIssue> inspectDemoConfig() {
        return inspect(previewConfig());
    }

    private List<ParsedNetworkElement> parseSample() throws Exception {
        try (InputStreamReader reader = new InputStreamReader(configSample.getInputStream(), StandardCharsets.UTF_8)) {
            return parser.parse(reader);
        }
    }

    private List<ConfigIssue> inspect(List<ParsedNetworkElement> elements) {
        return checks.stream()
                .flatMap(check -> check.inspect(elements).stream())
                .toList();
    }

    private List<MetricRecord> materializeMetrics(List<ParsedNetworkElement> elements, List<ConfigIssue> issues) {
        List<String> errorElementIds = issues.stream()
                .filter(issue -> issue.severity() == IssueSeverity.ERROR)
                .map(ConfigIssue::neId)
                .toList();

        List<MetricRecord> records = new ArrayList<>();
        for (ParsedNetworkElement element : elements) {
            if (errorElementIds.contains(element.neId())) {
                continue;
            }
            dacCdrGateway.findCdrs(element).forEach(cdr -> element.counters().forEach(counter -> {
                if (cdr.counters().containsKey(counter)) {
                    records.add(new MetricRecord(
                            element.neId(),
                            element.vendor(),
                            element.region(),
                            element.elementType(),
                            element.category(),
                            counter,
                            cdr.counters().get(counter),
                            cdr.cdrTime()
                    ));
                }
            }));
        }
        return records;
    }
}
