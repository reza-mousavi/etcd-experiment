package com.rezamda.etcd.config;

import java.util.List;
import java.util.Objects;

public record EtcdClientConfig(
        List<String> endpoints,
        ClientSettings clientSettings,
        ConsistencySettings consistencySettings
) {

    public record ClientSettings(
            long connectTimeoutMs,
            long retryDelayMs,
            long retryMaxDurationMs,
            long keepaliveTimeSeconds,
            long keepaliveTimeoutSeconds
    ) {
    }

    public record ConsistencySettings(
            int burstWrites,
            boolean serializableReads
    ) {
    }

}