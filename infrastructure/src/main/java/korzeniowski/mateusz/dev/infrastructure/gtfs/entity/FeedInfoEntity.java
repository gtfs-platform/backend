package korzeniowski.mateusz.dev.infrastructure.gtfs.entity;

import java.time.LocalDate;

public record FeedInfoEntity(
        String feedPublisherName,
        String feedPublisherUrl,
        String feedLang,
        LocalDate feedStartDate,
        LocalDate feedEndDate,
        String feedVersion,
        String feedContactEmail,
        String feedContactUrl
) {
}
