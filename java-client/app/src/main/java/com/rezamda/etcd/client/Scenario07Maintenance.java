package com.rezamda.etcd.client;

import com.rezamda.etcd.config.EtcdClientBuilder;
import com.rezamda.etcd.config.EtcdClientConfigLoader;
import io.etcd.jetcd.Maintenance;
import io.etcd.jetcd.cluster.Member;
import io.etcd.jetcd.maintenance.StatusResponse;
import lombok.extern.slf4j.Slf4j;

import java.net.URI;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Slf4j
public class Scenario07Maintenance {

    public static void main(String[] args) throws Exception {
        var config = EtcdClientConfigLoader.load();

        try (var client = EtcdClientBuilder.build(config)) {
            log.info("Get list of cluster members...");
            var clusterClient = client.getClusterClient();
            var maintenanceClient = client.getMaintenanceClient();

            var collected = config.endpoints().stream()
                    .collect(Collectors.toMap(
                            Function.identity(),
                            uri -> statusResponse(maintenanceClient, uri)));

            collected
                    .entrySet()
                    .forEach(entry ->
                            log.info("Member : {}, raftIndex: {}, raftTerm: {}, leaderId: {}",
                                    entry.getKey(),
                                    entry.getValue().getRaftIndex(),
                                    entry.getValue().getRaftTerm(),
                                    String.format("%016x", entry.getValue().getLeader())));


        }
    }

    private static StatusResponse statusResponse(Maintenance client, String target) {
        log.info("Get status for : {}", target);
        try {
            return client.statusMember(target).get();
        } catch (InterruptedException | ExecutionException e) {
            throw new RuntimeException(e);
        }
    }

}
