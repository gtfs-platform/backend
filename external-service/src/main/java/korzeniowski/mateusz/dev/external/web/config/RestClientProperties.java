package korzeniowski.mateusz.dev.external.web.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "gtfs.feeds")
public record RestClientProperties(
        String staticUrl,
        String tripUpdatesUrl,
        String vehiclePositionsUrl,
        String alertsUrl
) {
}
