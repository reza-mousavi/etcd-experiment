package com.rezamda.etcd.client;

import com.rezamda.etcd.config.EtcdClientBuilder;
import com.rezamda.etcd.config.EtcdClientConfigLoader;
import io.etcd.jetcd.ByteSequence;
import io.etcd.jetcd.options.GetOption;
import lombok.extern.slf4j.Slf4j;

import java.nio.charset.StandardCharsets;

@Slf4j
public class Scenario05EventualConsistency {

    public static void main(String[] args) throws Exception {
        var config = EtcdClientConfigLoader.load();

        try (var client = EtcdClientBuilder.build(config)) {

            var kv = client.getKVClient();
            var key = ByteSequence.from("/test/java/consistency", StandardCharsets.UTF_8);

            for (int i = 1; i <= 100; i++) {
                kv.put(key, ByteSequence.from("v" + i, StandardCharsets.UTF_8)).get();
            }

            var linearizable = kv.get(key).get();
            var serializable = kv.get(key, GetOption.builder().withSerializable(true).build()).get();

            log.info("Linearizable rev={}, val={}",
                    linearizable.getHeader().getRevision(),
                    linearizable.getKvs().get(0).getValue().toString(StandardCharsets.UTF_8));
            log.info("Serializable rev={}, val={}",
                    serializable.getHeader().getRevision(),
                    serializable.getKvs().get(0).getValue().toString(StandardCharsets.UTF_8));
        }
    }
}
