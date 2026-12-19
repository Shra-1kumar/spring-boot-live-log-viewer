package com.example.logviewer.config;
import org.springframework.boot.context.properties.ConfigurationProperties;
@ConfigurationProperties(prefix = "logviewer")
public record LogStreamProperties(
		String filePath,
        int tailLines,
        long pollIntervalMs,
        long emitterTimeoutMs) {

}
