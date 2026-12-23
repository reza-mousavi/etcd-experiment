package com.rezamda.etcd.client;

import com.rezamda.etcd.config.EtcdClientBuilder;
import com.rezamda.etcd.config.EtcdClientConfigLoader;
import io.etcd.jetcd.ByteSequence;
import io.etcd.jetcd.op.Cmp;
import io.etcd.jetcd.op.CmpTarget;
import io.etcd.jetcd.op.Op;
import lombok.extern.slf4j.Slf4j;

import java.nio.charset.StandardCharsets;

@Slf4j
public class Scenario04Transaction {

    public static void main(String[] args) throws Exception {
        var config = EtcdClientConfigLoader.load();

        try (var client = EtcdClientBuilder.build(config)) {

            var kv = client.getKVClient();
            var lockKey = ByteSequence.from("/test/java/lock", StandardCharsets.UTF_8);

            kv.put(lockKey, ByteSequence.from("free", StandardCharsets.UTF_8)).get();

            var txn1 = kv.txn()
                    .If(new Cmp(lockKey, Cmp.Op.EQUAL, CmpTarget.value(ByteSequence.from("free", StandardCharsets.UTF_8))))
                    .Then(Op.put(lockKey, ByteSequence.from("held", StandardCharsets.UTF_8), io.etcd.jetcd.options.PutOption.DEFAULT))
                    .Else(Op.get(lockKey, io.etcd.jetcd.options.GetOption.DEFAULT))
                    .commit()
                    .get();
            log.info("Txn 1 succeeded: {}", txn1.isSucceeded());

            for (int i = 1; i <= 10; i++) {
                long start = System.nanoTime();
                try {
                    var k = ByteSequence.from("/test/java/failover-" + i, StandardCharsets.UTF_8);
                    kv.put(k, ByteSequence.from("ok-" + i, StandardCharsets.UTF_8)).get();
                    long ms = (System.nanoTime() - start) / 1_000_000;
                    log.info("Iteration {}: PUT ok in {} ms", i, ms);
                } catch (Exception e) {
                    long ms = (System.nanoTime() - start) / 1_000_000;
                    log.info("Iteration {}: FAILED in {} ms -> {}", i, ms, e.getMessage());
                }
                Thread.sleep(1000);
            }
        }
    }
}
