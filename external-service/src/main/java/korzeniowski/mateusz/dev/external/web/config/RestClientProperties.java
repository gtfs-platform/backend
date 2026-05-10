package korzeniowski.mateusz.dev.external.web.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "gtfs")
public record RestClientProperties(
        String baseUrl,
        Feeds feeds
) {
    public record Feeds(
            String staticPath,
            String tripUpdatesPath,
            String vehiclePositionsPath,
            String alertsPath
    ) {
    }

}
