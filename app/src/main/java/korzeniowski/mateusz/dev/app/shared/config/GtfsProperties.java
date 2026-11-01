package korzeniowski.mateusz.dev.app.shared.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "gtfs")
public record GtfsProperties(String dataLocale) {
}
