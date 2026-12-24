package com.rezamda.etcd.client;

import com.rezamda.etcd.config.EtcdClientBuilder;
import com.rezamda.etcd.config.EtcdClientConfigLoader;
import io.etcd.jetcd.ByteSequence;
import io.etcd.jetcd.KV;
import io.etcd.jetcd.options.DeleteOption;
import io.etcd.jetcd.options.GetOption;
import lombok.extern.slf4j.Slf4j;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Arrays;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Semaphore;
import java.util.stream.IntStream;

@Slf4j
public class Scenario08Loop {

    private static final String SUBPATH = "/test/java/items/";
    private static final int COUNT = 100000;
    private static final int MAX_IN_FLIGHT = 256;
    private static final int PAGE_SIZE = 2_000;

    public static void main(String[] args) throws Exception {
        var config = EtcdClientConfigLoader.load();

        try (var client = EtcdClientBuilder.build(config)) {
            KV kv = client.getKVClient();
            Semaphore permits = new Semaphore(MAX_IN_FLIGHT);

            long startNanos = System.nanoTime();

            CompletableFuture<?>[] futures = IntStream.range(0, COUNT)
                    .mapToObj(i -> {
                        permits.acquireUninterruptibly();
                        ByteSequence key = ByteSequence.from(SUBPATH + UUID.randomUUID(), StandardCharsets.UTF_8);
                        String payload = String.format("{\"index\":%d,\"status\":\"synced\",\"ts\":\"%s\"}", i, Instant.now());
                        ByteSequence value = ByteSequence.from(payload, StandardCharsets.UTF_8);

                        return kv.put(key, value)
                                .whenComplete((resp, err) -> permits.release());
                    })
                    .toArray(CompletableFuture[]::new);

            CompletableFuture.allOf(futures).get();

            double elapsedSec = (System.nanoTime() - startNanos) / 1_000_000_000.0;
            log.info("Wrote {} UUID keys under {} in {}s ({} writes/s)",
                    COUNT, SUBPATH, elapsedSec, Math.round(COUNT / elapsedSec));

            ByteSequence prefix = ByteSequence.from(SUBPATH, StandardCharsets.UTF_8);
            ByteSequence prefixEnd = prefixEndOf(prefix);

            long totalCount = countKeysInRange(kv, prefix, prefixEnd);
            log.info("Paged prefix count: {}", totalCount);

            // Cleanup in paged ranges so delete doesn't overload etcd
            //long deletedTotal = deleteKeysInRange(kv, prefix, prefixEnd);
            //log.info("Deleted {} keys under {}", deletedTotal, SUBPATH);
        }
    }

    private static long countKeysInRange(KV kv, ByteSequence startKey, ByteSequence endKey) throws Exception {
        long total = 0;
        ByteSequence cursor = startKey;

        while (true) {
            GetOption option = GetOption.builder()
                    .withRange(endKey)
                    .withLimit(PAGE_SIZE)
                    .withKeysOnly(true)
                    .build();

            var resp = kv.get(cursor, option).get();
            var kvs = resp.getKvs();
            total += kvs.size();

            if (!resp.isMore() || kvs.isEmpty()) {
                break;
            }

            cursor = nextKey(kvs.get(kvs.size() - 1).getKey());
        }

        return total;
    }

    private static long deleteKeysInRange(KV kv, ByteSequence startKey, ByteSequence endKey) throws Exception {
        long deleted = 0;
        ByteSequence cursor = startKey;

        while (true) {
            GetOption getOption = GetOption.builder()
                    .withRange(endKey)
                    .withLimit(PAGE_SIZE)
                    .withKeysOnly(true)
                    .build();

            var page = kv.get(cursor, getOption).get();
            var kvs = page.getKvs();
            if (kvs.isEmpty()) {
                break;
            }

            ByteSequence batchStart = kvs.get(0).getKey();
            ByteSequence batchEnd = nextKey(kvs.get(kvs.size() - 1).getKey());

            var delResp = kv.delete(batchStart, DeleteOption.builder().withRange(batchEnd).build()).get();
            deleted += delResp.getDeleted();

            if (!page.isMore()) {
                break;
            }

            cursor = batchEnd;
        }

        return deleted;
    }

    private static ByteSequence prefixEndOf(ByteSequence prefix) {
        byte[] bytes = Arrays.copyOf(prefix.getBytes(), prefix.getBytes().length);
        for (int i = bytes.length - 1; i >= 0; i--) {
            if ((bytes[i] & 0xFF) < 0xFF) {
                bytes[i]++;
                return ByteSequence.from(Arrays.copyOf(bytes, i + 1));
            }
        }
        return ByteSequence.from(new byte[]{0});
    }

    private static ByteSequence nextKey(ByteSequence key) {
        byte[] src = key.getBytes();
        byte[] next = Arrays.copyOf(src, src.length + 1);
        next[src.length] = 0x00;
        return ByteSequence.from(next);
    }
}