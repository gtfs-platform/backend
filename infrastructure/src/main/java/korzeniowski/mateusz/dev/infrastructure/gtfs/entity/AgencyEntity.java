package korzeniowski.mateusz.dev.infrastructure.gtfs.entity;

public record AgencyEntity(
        String agencyId,
        String agencyName,
        String agencyUrl,
        String agencyTimezone,
        String agencyLang,
        String agencyPhone,
        String agencyFareUrl,
        String agencyEmail
) {
}
