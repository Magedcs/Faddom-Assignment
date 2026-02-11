package com.faddom.performance.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.ec2.Ec2Client;
import software.amazon.awssdk.services.ec2.model.*;

import java.util.Optional;

@Service
public class EC2Service {

    @Autowired
    private Ec2Client ec2Client;

    @Value("${aws.instance.protection.enabled:false}")
    private boolean instanceProtectionEnabled;

    public Optional<String> findInstanceIdByPrivateIp(String privateIp) {
        DescribeInstancesRequest request = DescribeInstancesRequest.builder()
            .filters(
                Filter.builder()
                    .name("private-ip-address")
                    .values(privateIp)
                    .build()
            )
            .build();

        DescribeInstancesResponse response = ec2Client.describeInstances(request);
        
        return response.reservations().stream()
            .flatMap(reservation -> reservation.instances().stream())
            .filter(instance -> instance.state().name() != InstanceStateName.TERMINATED)
            .map(Instance::instanceId)
            .findFirst();
    }

    public void enableInstanceProtection(String instanceId) {
        if (!instanceProtectionEnabled) {
            return;
        }

        ModifyInstanceAttributeRequest request = ModifyInstanceAttributeRequest.builder()
            .instanceId(instanceId)
            .disableApiTermination(AttributeBooleanValue.builder().value(true).build())
            .build();

        ec2Client.modifyInstanceAttribute(request);
    }

    public void disableInstanceProtection(String instanceId) {
        ModifyInstanceAttributeRequest request = ModifyInstanceAttributeRequest.builder()
            .instanceId(instanceId)
            .disableApiTermination(AttributeBooleanValue.builder().value(false).build())
            .build();

        ec2Client.modifyInstanceAttribute(request);
    }

    public boolean isInstanceProtected(String instanceId) {
        DescribeInstanceAttributeRequest request = DescribeInstanceAttributeRequest.builder()
            .instanceId(instanceId)
            .attribute("disableApiTermination")
            .build();

        DescribeInstanceAttributeResponse response = ec2Client.describeInstanceAttribute(request);
        return response.disableApiTermination().value();
    }

    public Instance getInstanceDetails(String instanceId) {
        DescribeInstancesRequest request = DescribeInstancesRequest.builder()
            .instanceIds(instanceId)
            .build();

        DescribeInstancesResponse response = ec2Client.describeInstances(request);
        
        return response.reservations().stream()
            .flatMap(reservation -> reservation.instances().stream())
            .filter(instance -> instance.instanceId().equals(instanceId))
            .findFirst()
            .orElse(null);
    }
}
