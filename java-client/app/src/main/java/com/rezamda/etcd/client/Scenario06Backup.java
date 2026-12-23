package com.rezamda.etcd.client;

import com.rezamda.etcd.config.EtcdClientBuilder;
import com.rezamda.etcd.config.EtcdClientConfigLoader;
import io.etcd.jetcd.ByteSequence;
import io.etcd.jetcd.options.DeleteOption;
import lombok.extern.slf4j.Slf4j;

import java.nio.charset.StandardCharsets;

@Slf4j
public class Scenario06Backup {

    public static void main(String[] args) throws Exception {
        var config = EtcdClientConfigLoader.load();

        try (var client = EtcdClientBuilder.build(config)) {

            var kv = client.getKVClient();
            var prefix = ByteSequence.from("/test/java/", StandardCharsets.UTF_8);
            var deleted = kv.delete(prefix, DeleteOption.builder().isPrefix(true).build()).get();
            log.info("Deleted keys under /test/java/: {}", deleted.getDeleted());
        }
    }
}
