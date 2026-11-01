package korzeniowski.mateusz.dev.app.feed;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "gtfs.client")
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
