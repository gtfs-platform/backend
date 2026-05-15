package korzeniowski.mateusz.dev.service.gtfs;

import korzeniowski.mateusz.dev.infrastructure.gtfs.entity.AgencyEntity;
import korzeniowski.mateusz.dev.infrastructure.gtfs.entity.CalendarDateEntity;
import korzeniowski.mateusz.dev.infrastructure.gtfs.entity.CalendarEntity;
import korzeniowski.mateusz.dev.infrastructure.gtfs.entity.FeedInfoEntity;
import korzeniowski.mateusz.dev.infrastructure.gtfs.entity.RouteEntity;
import korzeniowski.mateusz.dev.infrastructure.gtfs.entity.ShapeEntity;
import korzeniowski.mateusz.dev.infrastructure.gtfs.entity.StopEntity;
import korzeniowski.mateusz.dev.infrastructure.gtfs.entity.StopTimeEntity;
import korzeniowski.mateusz.dev.infrastructure.gtfs.entity.TripEntity;
import lombok.RequiredArgsConstructor;
import org.jooq.DSLContext;
import org.postgresql.copy.CopyManager;
import org.postgresql.core.BaseConnection;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PipedInputStream;
import java.io.PipedOutputStream;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.Duration;
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import static korzeniowski.mateusz.dev.infrastructure.gtfs.jooq.Tables.FEED_INFO;

@Component
@RequiredArgsConstructor
public class GtfsBulkLoader {
    private final DSLContext dsl;

    public String currentFeedVersion() {
        return dsl.select(FEED_INFO.FEED_VERSION)
                .from(FEED_INFO)
                .limit(1)
                .fetchOneInto(String.class);
    }

    @Transactional
    public void replace(GtfsStaticData data) {
        var provider = dsl.configuration().connectionProvider();
        var conn = provider.acquire();
        try {
            truncateAll(conn);
            var pgConn = conn.unwrap(BaseConnection.class);
            var cm = new CopyManager(pgConn);
            copyAgencies(data.agencies(), cm);
            copyRoutes(data.routes(), cm);
            copyCalendars(data.calendars(), cm);
            copyCalendarDates(data.calendarDates(), cm);
            copyStops(data.stops(), cm);
            copyShapes(data.shapes(), cm);
            copyTrips(data.trips(), cm);
            copyStopTimes(data.stopTimes(), cm);
            copyFeedInfos(data.feedInfos(), cm);
        } catch (SQLException | IOException ex) {
            throw new RuntimeException("GTFS bulk load failed", ex);
        } finally {
            provider.release(conn);
        }
    }

    private void truncateAll(Connection conn) throws SQLException {
        try (var stmt = conn.createStatement()) {
            stmt.execute("TRUNCATE agency, routes, calendar, calendar_dates, trips, stops, stop_times, shapes, feed_info");
        }
    }

    private void copyAgencies(List<AgencyEntity> agencies, CopyManager cm) throws SQLException, IOException {
        copy(agencies, cm,
                "COPY agency (agency_id, agency_name, agency_url, agency_timezone, agency_lang, agency_phone, agency_fare_url, agency_email) FROM STDIN (NULL '\\N')",
                (writer, agency) -> {
                    writer.write(text(agency.agencyId()));
                    writer.write('\t');
                    writer.write(text(agency.agencyName()));
                    writer.write('\t');
                    writer.write(text(agency.agencyUrl()));
                    writer.write('\t');
                    writer.write(text(agency.agencyTimezone()));
                    writer.write('\t');
                    writer.write(text(agency.agencyLang()));
                    writer.write('\t');
                    writer.write(text(agency.agencyPhone()));
                    writer.write('\t');
                    writer.write(text(agency.agencyFareUrl()));
                    writer.write('\t');
                    writer.write(text(agency.agencyEmail()));
                    writer.write('\n');
                });
    }

    private void copyRoutes(List<RouteEntity> routes, CopyManager cm) throws SQLException, IOException {
        copy(routes, cm,
                "COPY routes (route_id, agency_id, route_short_name, route_long_name, route_desc, route_type, route_url, route_color, route_text_color, route_sort_order, continuous_pickup, continuous_drop_off) FROM STDIN (NULL '\\N')",
                (writer, route) -> {
                    writer.write(text(route.routeId()));
                    writer.write('\t');
                    writer.write(text(route.agencyId()));
                    writer.write('\t');
                    writer.write(text(route.routeShortName()));
                    writer.write('\t');
                    writer.write(text(route.routeLongName()));
                    writer.write('\t');
                    writer.write(text(route.routeDesc()));
                    writer.write('\t');
                    writer.write(number(route.routeType()));
                    writer.write('\t');
                    writer.write(text(route.routeUrl()));
                    writer.write('\t');
                    writer.write(text(route.routeColor()));
                    writer.write('\t');
                    writer.write(text(route.routeTextColor()));
                    writer.write('\t');
                    writer.write(number(route.routeSortOrder()));
                    writer.write('\t');
                    writer.write(number(route.continuousPickup()));
                    writer.write('\t');
                    writer.write(number(route.continuousDropOff()));
                    writer.write('\n');
                });
    }

    private void copyCalendars(List<CalendarEntity> calendars, CopyManager cm) throws SQLException, IOException {
        copy(calendars, cm,
                "COPY calendar (service_id, monday, tuesday, wednesday, thursday, friday, saturday, sunday, start_date, end_date) FROM STDIN (NULL '\\N')",
                (writer, calendar) -> {
                    writer.write(text(calendar.serviceId()));
                    writer.write('\t');
                    writer.write(bool(calendar.monday()));
                    writer.write('\t');
                    writer.write(bool(calendar.tuesday()));
                    writer.write('\t');
                    writer.write(bool(calendar.wednesday()));
                    writer.write('\t');
                    writer.write(bool(calendar.thursday()));
                    writer.write('\t');
                    writer.write(bool(calendar.friday()));
                    writer.write('\t');
                    writer.write(bool(calendar.saturday()));
                    writer.write('\t');
                    writer.write(bool(calendar.sunday()));
                    writer.write('\t');
                    writer.write(date(calendar.startDate()));
                    writer.write('\t');
                    writer.write(date(calendar.endDate()));
                    writer.write('\n');
                });
    }

    private void copyCalendarDates(List<CalendarDateEntity> calendarDates, CopyManager cm) throws SQLException, IOException {
        copy(calendarDates, cm,
                "COPY calendar_dates (service_id, date, exception_type) FROM STDIN (NULL '\\N')",
                (writer, calendarDate) -> {
                    writer.write(text(calendarDate.serviceId()));
                    writer.write('\t');
                    writer.write(date(calendarDate.date()));
                    writer.write('\t');
                    writer.write(number(calendarDate.exceptionType()));
                    writer.write('\n');
                });
    }

    private void copyStops(List<StopEntity> stops, CopyManager cm) throws SQLException, IOException {
        copy(stops, cm,
                "COPY stops (stop_id, stop_code, stop_name, stop_desc, stop_lat, stop_lon, zone_id, stop_url, location_type, parent_station, stop_timezone, wheelchair_boarding) FROM STDIN (NULL '\\N')",
                (writer, stop) -> {
                    writer.write(text(stop.stopId()));
                    writer.write('\t');
                    writer.write(text(stop.stopCode()));
                    writer.write('\t');
                    writer.write(text(stop.stopName()));
                    writer.write('\t');
                    writer.write(text(stop.stopDesc()));
                    writer.write('\t');
                    writer.write(number(stop.stopLat()));
                    writer.write('\t');
                    writer.write(number(stop.stopLon()));
                    writer.write('\t');
                    writer.write(text(stop.zoneId()));
                    writer.write('\t');
                    writer.write(text(stop.stopUrl()));
                    writer.write('\t');
                    writer.write(number(stop.locationType()));
                    writer.write('\t');
                    writer.write(text(stop.parentStation()));
                    writer.write('\t');
                    writer.write(text(stop.stopTimezone()));
                    writer.write('\t');
                    writer.write(number(stop.wheelchairBoarding()));
                    writer.write('\n');
                });
    }

    private void copyShapes(List<ShapeEntity> shapes, CopyManager cm) throws SQLException, IOException {
        copy(shapes, cm,
                "COPY shapes (shape_id, shape_pt_lat, shape_pt_lon, shape_pt_sequence, shape_dist_traveled) FROM STDIN (NULL '\\N')",
                (writer, shape) -> {
                    writer.write(text(shape.shapeId()));
                    writer.write('\t');
                    writer.write(number(shape.shapePtLat()));
                    writer.write('\t');
                    writer.write(number(shape.shapePtLon()));
                    writer.write('\t');
                    writer.write(number(shape.shapePtSequence()));
                    writer.write('\t');
                    writer.write(number(shape.shapeDistTraveled()));
                    writer.write('\n');
                });
    }

    private void copyTrips(List<TripEntity> trips, CopyManager cm) throws SQLException, IOException {
        copy(trips, cm,
                "COPY trips (trip_id, route_id, service_id, trip_headsign, trip_short_name, direction_id, block_id, shape_id, wheelchair_accessible, bikes_allowed) FROM STDIN (NULL '\\N')",
                (writer, trip) -> {
                    writer.write(text(trip.tripId()));
                    writer.write('\t');
                    writer.write(text(trip.routeId()));
                    writer.write('\t');
                    writer.write(text(trip.serviceId()));
                    writer.write('\t');
                    writer.write(text(trip.tripHeadsign()));
                    writer.write('\t');
                    writer.write(text(trip.tripShortName()));
                    writer.write('\t');
                    writer.write(number(trip.directionId()));
                    writer.write('\t');
                    writer.write(text(trip.blockId()));
                    writer.write('\t');
                    writer.write(text(trip.shapeId()));
                    writer.write('\t');
                    writer.write(number(trip.wheelchairAccessible()));
                    writer.write('\t');
                    writer.write(number(trip.bikesAllowed()));
                    writer.write('\n');
                });
    }

    private void copyStopTimes(List<StopTimeEntity> stopTimes, CopyManager cm) throws SQLException, IOException {
        copy(stopTimes, cm,
                "COPY stop_times (trip_id, arrival_time, departure_time, stop_id, stop_sequence, stop_headsign, pickup_type, drop_off_type, shape_dist_traveled, timepoint) FROM STDIN (NULL '\\N')",
                (writer, stopTime) -> {
                    writer.write(text(stopTime.tripId()));
                    writer.write('\t');
                    writer.write(interval(stopTime.arrivalTime()));
                    writer.write('\t');
                    writer.write(interval(stopTime.departureTime()));
                    writer.write('\t');
                    writer.write(text(stopTime.stopId()));
                    writer.write('\t');
                    writer.write(number(stopTime.stopSequence()));
                    writer.write('\t');
                    writer.write(text(stopTime.stopHeadsign()));
                    writer.write('\t');
                    writer.write(number(stopTime.pickupType()));
                    writer.write('\t');
                    writer.write(number(stopTime.dropOffType()));
                    writer.write('\t');
                    writer.write(number(stopTime.shapeDistTraveled()));
                    writer.write('\t');
                    writer.write(number(stopTime.timepoint()));
                    writer.write('\n');
                });
    }

    private void copyFeedInfos(List<FeedInfoEntity> feedInfos, CopyManager cm) throws SQLException, IOException {
        copy(feedInfos, cm,
                "COPY feed_info (feed_publisher_name, feed_publisher_url, feed_lang, feed_start_date, feed_end_date, feed_version, feed_contact_email, feed_contact_url) FROM STDIN (NULL '\\N')",
                (writer, feedInfo) -> {
                    writer.write(text(feedInfo.feedPublisherName()));
                    writer.write('\t');
                    writer.write(text(feedInfo.feedPublisherUrl()));
                    writer.write('\t');
                    writer.write(text(feedInfo.feedLang()));
                    writer.write('\t');
                    writer.write(date(feedInfo.feedStartDate()));
                    writer.write('\t');
                    writer.write(date(feedInfo.feedEndDate()));
                    writer.write('\t');
                    writer.write(text(feedInfo.feedVersion()));
                    writer.write('\t');
                    writer.write(text(feedInfo.feedContactEmail()));
                    writer.write('\t');
                    writer.write(text(feedInfo.feedContactUrl()));
                    writer.write('\n');
                });
    }

    private <T> void copy(List<T> entities, CopyManager cm, String sql, RowWriter<T> rowWriter)
            throws SQLException, IOException {
        var pipedIn = new PipedInputStream(65536);
        var pipedOut = new PipedOutputStream(pipedIn);
        var error = new AtomicReference<Exception>();

        Thread.ofVirtual().start(() -> {
            try (var writer = new BufferedWriter(new OutputStreamWriter(pipedOut, StandardCharsets.UTF_8))) {
                for (T entity : entities) {
                    rowWriter.write(writer, entity);
                }
            } catch (Exception ex) {
                error.set(ex);
            }
        });

        try {
            cm.copyIn(sql, pipedIn);
        } catch (Exception ex) {
            try {
                pipedIn.close();
            } catch (IOException ignored) {
            }
            throw ex;
        }

        if (error.get() != null) {
            throw new RuntimeException("COPY data error", error.get());
        }
    }

    @FunctionalInterface
    private interface RowWriter<T> {
        void write(Writer writer, T entity) throws IOException;
    }

    private static String text(String value) {
        if (value == null) return "\\N";
        return value.replace("\\", "\\\\").replace("\t", "\\t").replace("\n", "\\n").replace("\r", "\\r");
    }

    private static String number(Number value) {
        return value == null ? "\\N" : value.toString();
    }

    private static String bool(Boolean value) {
        return value == null ? "\\N" : (value ? "t" : "f");
    }

    private static String date(LocalDate value) {
        return value == null ? "\\N" : value.toString();
    }

    private static String interval(Duration value) {
        if (value == null) return "\\N";
        long total = value.getSeconds();
        return String.format("%02d:%02d:%02d", total / 3600, (total % 3600) / 60, total % 60);
    }

}
