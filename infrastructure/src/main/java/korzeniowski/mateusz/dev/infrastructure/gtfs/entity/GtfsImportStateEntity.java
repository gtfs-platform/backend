package korzeniowski.mateusz.dev.infrastructure.gtfs.entity;

public record GtfsImportStateEntity(
        String etag,
        String lastModified
) {
}
