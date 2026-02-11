package com.faddom.performance.controller;

import com.faddom.performance.dto.PerformanceRequest;
import com.faddom.performance.dto.PerformanceResponse;
import com.faddom.performance.service.CloudWatchService;
import com.faddom.performance.service.EC2Service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import software.amazon.awssdk.services.cloudwatch.model.Datapoint;
import software.amazon.awssdk.services.ec2.model.Instance;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/performance")
@CrossOrigin(origins = "*")
public class PerformanceController {

    @Autowired
    private CloudWatchService cloudWatchService;

    @Autowired
    private EC2Service ec2Service;

    @PostMapping("/cpu")
    public ResponseEntity<PerformanceResponse> getCpuPerformance(@RequestBody PerformanceRequest request) {
        try {
            // Find instance ID from private IP
            Optional<String> instanceIdOpt = ec2Service.findInstanceIdByPrivateIp(request.getIpAddress());
            
            if (instanceIdOpt.isEmpty()) {
                return ResponseEntity.badRequest()
                    .body(new PerformanceResponse(
                        null, 
                        request.getIpAddress(), 
                        null, 
                        false, 
                        "ERROR", 
                        "Instance not found for IP address: " + request.getIpAddress()
                    ));
            }

            String instanceId = instanceIdOpt.get();

            // Enable instance protection if requested
            if (request.isProtectInstance()) {
                ec2Service.enableInstanceProtection(instanceId);
            }

            // Get CPU utilization data
            List<Datapoint> datapoints = cloudWatchService.getCpuUtilizationLegacy(
                instanceId, 
                request.getTimePeriodMinutes(), 
                request.getIntervalMinutes()
            );

            // Convert to response format
            List<PerformanceResponse.CpuDataPoint> cpuData = datapoints.stream()
                .map(dp -> new PerformanceResponse.CpuDataPoint(dp.timestamp(), dp.average()))
                .sorted((a, b) -> a.getTimestamp().compareTo(b.getTimestamp()))
                .collect(Collectors.toList());

            // Check if instance is protected
            boolean isProtected = ec2Service.isInstanceProtected(instanceId);

            PerformanceResponse response = new PerformanceResponse(
                instanceId,
                request.getIpAddress(),
                cpuData,
                isProtected,
                "SUCCESS",
                "CPU performance data retrieved successfully"
            );

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                .body(new PerformanceResponse(
                    null, 
                    request.getIpAddress(), 
                    null, 
                    false, 
                    "ERROR", 
                    "Failed to retrieve performance data: " + e.getMessage()
                ));
        }
    }

    @GetMapping("/instance/{ipAddress}")
    public ResponseEntity<Instance> getInstanceDetails(@PathVariable String ipAddress) {
        try {
            Optional<String> instanceIdOpt = ec2Service.findInstanceIdByPrivateIp(ipAddress);
            
            if (instanceIdOpt.isEmpty()) {
                return ResponseEntity.notFound().build();
            }

            Instance instance = ec2Service.getInstanceDetails(instanceIdOpt.get());
            return ResponseEntity.ok(instance);

        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @PostMapping("/instance/{instanceId}/protect")
    public ResponseEntity<String> protectInstance(@PathVariable String instanceId) {
        try {
            ec2Service.enableInstanceProtection(instanceId);
            return ResponseEntity.ok("Instance protection enabled for: " + instanceId);
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                .body("Failed to enable instance protection: " + e.getMessage());
        }
    }

    @DeleteMapping("/instance/{instanceId}/protect")
    public ResponseEntity<String> unprotectInstance(@PathVariable String instanceId) {
        try {
            ec2Service.disableInstanceProtection(instanceId);
            return ResponseEntity.ok("Instance protection disabled for: " + instanceId);
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                .body("Failed to disable instance protection: " + e.getMessage());
        }
    }
}
