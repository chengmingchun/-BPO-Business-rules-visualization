package com.bpo.brv.infrastructure.persistence;

import com.bpo.brv.domain.metric.MetricRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface MetricRecordRepository extends JpaRepository<MetricRecord, Long> {
    @Query("""
            select m.counterName as counterName, m.category as category, avg(m.counterValue) as avgValue, count(m) as sampleCount
            from MetricRecord m
            group by m.counterName, m.category
            order by m.counterName, m.category
            """)
    List<MetricSummaryProjection> summarize();

    List<MetricRecord> findTop200ByOrderByCdrTimeAsc();
}
