package com.faddom.performance.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.cloudwatch.CloudWatchClient;
import software.amazon.awssdk.services.cloudwatch.model.*;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

@Service
public class CloudWatchService {

    @Autowired
    private CloudWatchClient cloudWatchClient;

    public List<MetricDataResult> getCpuUtilization(String instanceId, int minutesBack, int periodMinutes) {
        Instant endTime = Instant.now();
        Instant startTime = endTime.minus(minutesBack, ChronoUnit.MINUTES);

        GetMetricDataRequest request = GetMetricDataRequest.builder()
            .metricDataQueries(
                MetricDataQuery.builder()
                    .id("cpuUtilization")
                    .metricStat(
                        MetricStat.builder()
                            .metric(
                                Metric.builder()
                                    .namespace("AWS/EC2")
                                    .metricName("CPUUtilization")
                                    .dimensions(
                                        Dimension.builder()
                                            .name("InstanceId")
                                            .value(instanceId)
                                            .build()
                                    )
                                    .build()
                            )
                            .period(periodMinutes * 60)
                            .stat("Average")
                            .build()
                    )
                    .returnData(true)
                    .build()
            )
            .startTime(startTime)
            .endTime(endTime)
            .build();

        GetMetricDataResponse response = cloudWatchClient.getMetricData(request);
        return response.metricDataResults();
    }

    public List<Datapoint> getCpuUtilizationLegacy(String instanceId, int minutesBack, int periodMinutes) {
        Instant endTime = Instant.now();
        Instant startTime = endTime.minus(minutesBack, ChronoUnit.MINUTES);

        GetMetricStatisticsRequest request = GetMetricStatisticsRequest.builder()
            .namespace("AWS/EC2")
            .metricName("CPUUtilization")
            .dimensions(
                Dimension.builder()
                    .name("InstanceId")
                    .value(instanceId)
                    .build()
            )
            .startTime(startTime)
            .endTime(endTime)
            .period(periodMinutes * 60)
            .statistics(Statistic.AVERAGE)
            .build();

        GetMetricStatisticsResponse response = cloudWatchClient.getMetricStatistics(request);
        return response.datapoints();
    }

    public String getInstanceIdFromPrivateIp(String privateIp) {
        // Note: This would typically require EC2 API calls to map IP to InstanceId
        // For now, we'll use a simple approach or return the IP as fallback
        return privateIp;
    }
}
