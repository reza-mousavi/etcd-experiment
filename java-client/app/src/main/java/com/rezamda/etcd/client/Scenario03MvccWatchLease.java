package com.rezamda.etcd.client;

import com.rezamda.etcd.config.EtcdClientBuilder;
import com.rezamda.etcd.config.EtcdClientConfigLoader;
import io.etcd.jetcd.ByteSequence;
import io.etcd.jetcd.Lease;
import io.etcd.jetcd.Watch;
import io.etcd.jetcd.options.GetOption;
import io.etcd.jetcd.options.PutOption;
import lombok.extern.slf4j.Slf4j;

import java.nio.charset.StandardCharsets;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

@Slf4j
public class Scenario03MvccWatchLease {

    public static void main(String[] args) throws Exception {
        var config = EtcdClientConfigLoader.load();

        try (var client = EtcdClientBuilder.build(config)) {

            var kv = client.getKVClient();
            Lease lease = client.getLeaseClient();
            Watch watch = client.getWatchClient();

            var key = ByteSequence.from("/test/java/mvcc", StandardCharsets.UTF_8);
            var r1 = kv.put(key, ByteSequence.from("v1", StandardCharsets.UTF_8)).get();
            kv.put(key, ByteSequence.from("v2", StandardCharsets.UTF_8)).get();

            long rev1 = r1.getHeader().getRevision();
            var historical = kv.get(key, GetOption.builder().withRevision(rev1).build()).get();
            log.info("Rev " + rev1 + " value: "
                    + historical.getKvs().get(0).getValue().toString(StandardCharsets.UTF_8));

            CountDownLatch events = new CountDownLatch(1);
            try (Watch.Watcher watcher = watch.watch(key, response -> {
                response.getEvents().forEach(ev ->
                        log.info("Watch event: " + ev.getEventType() + " -> "
                                + ev.getKeyValue().getValue().toString(StandardCharsets.UTF_8))
                );
                events.countDown();
            })) {
                long leaseId = lease.grant(10).get().getID();
                kv.put(
                        ByteSequence.from("/test/java/lease-key", StandardCharsets.UTF_8),
                        ByteSequence.from("ephemeral", StandardCharsets.UTF_8),
                        PutOption.builder().withLeaseId(leaseId).build()
                ).get();
                kv.put(key, ByteSequence.from("v3", StandardCharsets.UTF_8)).get();
                events.await(5, TimeUnit.SECONDS);
                log.info("Lease TTL remaining: " + lease.timeToLive(leaseId, io.etcd.jetcd.options.LeaseOption.DEFAULT).get().getTTL());
            }
        }
    }
}
