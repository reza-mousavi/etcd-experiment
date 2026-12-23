package com.rezamda.etcd.config;

import io.etcd.jetcd.Client;

import java.net.URI;
import java.time.Duration;

public class EtcdClientBuilder {

    public static Client build(EtcdClientConfig config) {
        var endpoints = config.endpoints().stream()
                .map(URI::create)
                .toList();

        var clientCfg = config.clientSettings();
        return Client.builder()
                .endpoints(endpoints)
                .connectTimeout(Duration.ofMillis(clientCfg.connectTimeoutMs()))
                .retryDelay(clientCfg.retryDelayMs())
                .retryMaxDuration(Duration.ofMillis(clientCfg.retryMaxDurationMs()))
                .keepaliveTime(Duration.ofSeconds(clientCfg.keepaliveTimeSeconds()))
                .keepaliveTimeout(Duration.ofSeconds(clientCfg.keepaliveTimeoutSeconds()))
                .build();
    }
}
