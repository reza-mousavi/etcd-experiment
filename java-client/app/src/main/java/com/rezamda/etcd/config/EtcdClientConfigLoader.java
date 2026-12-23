package com.rezamda.etcd.config;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;

import java.io.IOException;
import java.util.Objects;

public class EtcdClientConfigLoader {

    private static final ObjectMapper YAML = new ObjectMapper(new YAMLFactory())
            .enable(DeserializationFeature.FAIL_ON_NULL_FOR_PRIMITIVES)
            .enable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);


    public static EtcdClientConfig load() throws IOException {
        return load("/config.yml");
    }

    public static EtcdClientConfig load(String classpathResource) throws IOException {
        var in = Objects.requireNonNull(
                EtcdClientConfig.class.getResourceAsStream(classpathResource),
                "Missing YAML config: " + classpathResource
        );
        try (in) {
            return YAML.readValue(in, EtcdClientConfig.class);
        }
    }
}
