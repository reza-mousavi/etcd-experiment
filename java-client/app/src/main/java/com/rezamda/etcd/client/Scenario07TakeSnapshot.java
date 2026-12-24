package com.rezamda.etcd.client;

import com.rezamda.etcd.config.EtcdClientBuilder;
import com.rezamda.etcd.config.EtcdClientConfigLoader;
import io.etcd.jetcd.Maintenance;
import io.etcd.jetcd.api.MaintenanceGrpc;
import io.etcd.jetcd.api.SnapshotRequest;
import io.etcd.jetcd.api.SnapshotResponse;
import io.etcd.jetcd.maintenance.StatusResponse;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.io.OutputStream;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
public class Scenario07TakeSnapshot {

    public static void main(String[] args) throws Exception {
        var config = EtcdClientConfigLoader.load();

        try (var client = EtcdClientBuilder.build(config)) {
            log.info("Get list of cluster members...");
            var maintenanceClient = client.getMaintenanceClient();

            Map<String, StatusResponse> statuses = config.endpoints().stream()
                    .collect(Collectors.toMap(
                            Function.identity(),
                            uri -> statusResponse(maintenanceClient, uri)));

            statuses.forEach((endpoint, status) ->
                    log.info("Member : {}, raftIndex: {}, raftTerm: {}, leaderId: {}",
                            endpoint,
                            status.getRaftIndex(),
                            status.getRaftTerm(),
                            String.format("%016x", status.getLeader())));

            String snapshotEndpoint = pickSnapshotEndpoint(statuses);
            String formattedDate = DateTimeFormatter.ISO_INSTANT.format(Instant.now()
                    .truncatedTo(ChronoUnit.SECONDS))
                    .replace(":", "-");
            String filename = String.format("snapshot-%s.db", formattedDate);
            Path snapshotFile = Path.of("./snapshots").resolve(filename);
            saveSnapshot(snapshotEndpoint, snapshotFile);
            log.info("Snapshot saved to {}", snapshotFile.toAbsolutePath());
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

    private static String pickSnapshotEndpoint(Map<String, StatusResponse> statuses) {
        return statuses.entrySet().stream()
                .filter(e -> e.getValue().getLeader() != 0L)
                .map(Map.Entry::getKey)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("No leader reported by cluster endpoints"));
    }

    private static void saveSnapshot(String endpoint, Path outputFile) throws IOException {
        URI uri = URI.create(endpoint);
        String host = uri.getHost();
        int port = uri.getPort() > 0 ? uri.getPort() : 2379;

        Path absOutput = outputFile.toAbsolutePath();
        if (absOutput.getParent() != null) {
            Files.createDirectories(absOutput.getParent());
        }

        ManagedChannel channel = ManagedChannelBuilder
                .forAddress(host, port)
                .usePlaintext()
                .build();

        try {
            MaintenanceGrpc.MaintenanceBlockingStub stub = MaintenanceGrpc.newBlockingStub(channel);
            Iterator<SnapshotResponse> stream = stub.snapshot(SnapshotRequest.getDefaultInstance());

            long totalBytes = 0L;
            try (OutputStream out = Files.newOutputStream(absOutput)) {
                while (stream.hasNext()) {
                    SnapshotResponse chunk = stream.next();
                    byte[] bytes = chunk.getBlob().toByteArray();
                    if (bytes.length > 0) {
                        out.write(bytes);
                        totalBytes += bytes.length;
                    }
                }
            }

            if (totalBytes == 0L) {
                throw new IOException("Received empty snapshot stream from " + endpoint);
            }
        } finally {
            channel.shutdownNow();
            try {
                channel.awaitTermination(5, TimeUnit.SECONDS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }
}