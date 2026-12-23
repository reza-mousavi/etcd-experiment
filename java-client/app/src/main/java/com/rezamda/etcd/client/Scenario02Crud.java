package com.rezamda.etcd.client;

import com.rezamda.etcd.config.EtcdClientBuilder;
import com.rezamda.etcd.config.EtcdClientConfigLoader;
import io.etcd.jetcd.ByteSequence;
import io.etcd.jetcd.KV;
import io.etcd.jetcd.options.GetOption;
import lombok.extern.slf4j.Slf4j;

import java.nio.charset.StandardCharsets;

@Slf4j
public class Scenario02Crud {

    public static void main(String[] args) throws Exception {
        var config = EtcdClientConfigLoader.load();

        try (var client = EtcdClientBuilder.build(config)) {

            var kv = client.getKVClient();
            var key = ByteSequence.from("/test/java/status", StandardCharsets.UTF_8);

            kv.put(key, ByteSequence.from("active", StandardCharsets.UTF_8)).get();
            kv.put(key, ByteSequence.from("synced", StandardCharsets.UTF_8)).get();

            var resp = kv.get(key).get();
            log.info("Value: {}", resp.getKvs().get(0).getValue().toString(StandardCharsets.UTF_8));

            ByteSequence prefix = ByteSequence.from("/test/java/", StandardCharsets.UTF_8);
            var prefixResp = kv.get(prefix, GetOption.builder().isPrefix(true).build()).get();
            log.info("Prefix count: {}", prefixResp.getCount());

            kv.delete(key).get();
        }

    }
}
