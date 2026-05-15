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
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import static korzeniowski.mateusz.dev.infrastructure.gtfs.jooq.Tables.FEED_INFO;
import static korzeniowski.mateusz.dev.service.gtfs.GtfsCopyFormat.*;

@Component
@RequiredArgsConstructor
public class GtfsBulkLoader {
    private static final String COPY_AGENCY =
            "COPY agency (agency_id, agency_name, agency_url, agency_timezone, agency_lang, agency_phone, agency_fare_url, agency_email) FROM STDIN (NULL '\\N')";
    private static final String COPY_ROUTES =
            "COPY routes (route_id, agency_id, route_short_name, route_long_name, route_desc, route_type, route_url, route_color, route_text_color, route_sort_order, continuous_pickup, continuous_drop_off) FROM STDIN (NULL '\\N')";
    private static final String COPY_CALENDAR =
            "COPY calendar (service_id, monday, tuesday, wednesday, thursday, friday, saturday, sunday, start_date, end_date) FROM STDIN (NULL '\\N')";
    private static final String COPY_CALENDAR_DATES =
            "COPY calendar_dates (service_id, date, exception_type) FROM STDIN (NULL '\\N')";
    private static final String COPY_STOPS =
            "COPY stops (stop_id, stop_code, stop_name, stop_desc, stop_lat, stop_lon, zone_id, stop_url, location_type, parent_station, stop_timezone, wheelchair_boarding) FROM STDIN (NULL '\\N')";
    private static final String COPY_SHAPES =
            "COPY shapes (shape_id, shape_pt_lat, shape_pt_lon, shape_pt_sequence, shape_dist_traveled) FROM STDIN (NULL '\\N')";
    private static final String COPY_TRIPS =
            "COPY trips (trip_id, route_id, service_id, trip_headsign, trip_short_name, direction_id, block_id, shape_id, wheelchair_accessible, bikes_allowed) FROM STDIN (NULL '\\N')";
    private static final String COPY_STOP_TIMES =
            "COPY stop_times (trip_id, arrival_time, departure_time, stop_id, stop_sequence, stop_headsign, pickup_type, drop_off_type, shape_dist_traveled, timepoint) FROM STDIN (NULL '\\N')";
    private static final String COPY_FEED_INFO =
            "COPY feed_info (feed_publisher_name, feed_publisher_url, feed_lang, feed_start_date, feed_end_date, feed_version, feed_contact_email, feed_contact_url) FROM STDIN (NULL '\\N')";
    private static final String TRUNCATE_ALL =
            "TRUNCATE agency, routes, calendar, calendar_dates, trips, stops, stop_times, shapes, feed_info";
    private static final int PIPE_BUFFER_SIZE = 65536;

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
        if (conn == null) {
            throw new IllegalStateException("Could not acquire JDBC connection for GTFS bulk load");
        }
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
            stmt.execute(TRUNCATE_ALL);
        }
    }

    private void copyAgencies(List<AgencyEntity> agencies, CopyManager cm) throws SQLException, IOException {
        copy(agencies, cm, COPY_AGENCY,
                (writer, agency) -> new RowBuilder(writer)
                        .field(text(agency.agencyId()))
                        .field(text(agency.agencyName()))
                        .field(text(agency.agencyUrl()))
                        .field(text(agency.agencyTimezone()))
                        .field(text(agency.agencyLang()))
                        .field(text(agency.agencyPhone()))
                        .field(text(agency.agencyFareUrl()))
                        .field(text(agency.agencyEmail()))
                        .end());
    }

    private void copyRoutes(List<RouteEntity> routes, CopyManager cm) throws SQLException, IOException {
        copy(routes, cm, COPY_ROUTES,
                (writer, route) -> new RowBuilder(writer)
                        .field(text(route.routeId()))
                        .field(text(route.agencyId()))
                        .field(text(route.routeShortName()))
                        .field(text(route.routeLongName()))
                        .field(text(route.routeDesc()))
                        .field(number(route.routeType()))
                        .field(text(route.routeUrl()))
                        .field(text(route.routeColor()))
                        .field(text(route.routeTextColor()))
                        .field(number(route.routeSortOrder()))
                        .field(number(route.continuousPickup()))
                        .field(number(route.continuousDropOff()))
                        .end());
    }

    private void copyCalendars(List<CalendarEntity> calendars, CopyManager cm) throws SQLException, IOException {
        copy(calendars, cm, COPY_CALENDAR,
                (writer, calendar) -> new RowBuilder(writer)
                        .field(text(calendar.serviceId()))
                        .field(bool(calendar.monday()))
                        .field(bool(calendar.tuesday()))
                        .field(bool(calendar.wednesday()))
                        .field(bool(calendar.thursday()))
                        .field(bool(calendar.friday()))
                        .field(bool(calendar.saturday()))
                        .field(bool(calendar.sunday()))
                        .field(date(calendar.startDate()))
                        .field(date(calendar.endDate()))
                        .end());
    }

    private void copyCalendarDates(List<CalendarDateEntity> calendarDates, CopyManager cm) throws SQLException, IOException {
        copy(calendarDates, cm, COPY_CALENDAR_DATES,
                (writer, calendarDate) -> new RowBuilder(writer)
                        .field(text(calendarDate.serviceId()))
                        .field(date(calendarDate.date()))
                        .field(number(calendarDate.exceptionType()))
                        .end());
    }

    private void copyStops(List<StopEntity> stops, CopyManager cm) throws SQLException, IOException {
        copy(stops, cm, COPY_STOPS,
                (writer, stop) -> new RowBuilder(writer)
                        .field(text(stop.stopId()))
                        .field(text(stop.stopCode()))
                        .field(text(stop.stopName()))
                        .field(text(stop.stopDesc()))
                        .field(number(stop.stopLat()))
                        .field(number(stop.stopLon()))
                        .field(text(stop.zoneId()))
                        .field(text(stop.stopUrl()))
                        .field(number(stop.locationType()))
                        .field(text(stop.parentStation()))
                        .field(text(stop.stopTimezone()))
                        .field(number(stop.wheelchairBoarding()))
                        .end());
    }

    private void copyShapes(List<ShapeEntity> shapes, CopyManager cm) throws SQLException, IOException {
        copy(shapes, cm, COPY_SHAPES,
                (writer, shape) -> new RowBuilder(writer)
                        .field(text(shape.shapeId()))
                        .field(number(shape.shapePtLat()))
                        .field(number(shape.shapePtLon()))
                        .field(number(shape.shapePtSequence()))
                        .field(number(shape.shapeDistTraveled()))
                        .end());
    }

    private void copyTrips(List<TripEntity> trips, CopyManager cm) throws SQLException, IOException {
        copy(trips, cm, COPY_TRIPS,
                (writer, trip) -> new RowBuilder(writer)
                        .field(text(trip.tripId()))
                        .field(text(trip.routeId()))
                        .field(text(trip.serviceId()))
                        .field(text(trip.tripHeadsign()))
                        .field(text(trip.tripShortName()))
                        .field(number(trip.directionId()))
                        .field(text(trip.blockId()))
                        .field(text(trip.shapeId()))
                        .field(number(trip.wheelchairAccessible()))
                        .field(number(trip.bikesAllowed()))
                        .end());
    }

    private void copyStopTimes(List<StopTimeEntity> stopTimes, CopyManager cm) throws SQLException, IOException {
        copy(stopTimes, cm, COPY_STOP_TIMES,
                (writer, stopTime) -> new RowBuilder(writer)
                        .field(text(stopTime.tripId()))
                        .field(interval(stopTime.arrivalTime()))
                        .field(interval(stopTime.departureTime()))
                        .field(text(stopTime.stopId()))
                        .field(number(stopTime.stopSequence()))
                        .field(text(stopTime.stopHeadsign()))
                        .field(number(stopTime.pickupType()))
                        .field(number(stopTime.dropOffType()))
                        .field(number(stopTime.shapeDistTraveled()))
                        .field(number(stopTime.timepoint()))
                        .end());
    }

    private void copyFeedInfos(List<FeedInfoEntity> feedInfos, CopyManager cm) throws SQLException, IOException {
        copy(feedInfos, cm, COPY_FEED_INFO,
                (writer, feedInfo) -> new RowBuilder(writer)
                        .field(text(feedInfo.feedPublisherName()))
                        .field(text(feedInfo.feedPublisherUrl()))
                        .field(text(feedInfo.feedLang()))
                        .field(date(feedInfo.feedStartDate()))
                        .field(date(feedInfo.feedEndDate()))
                        .field(text(feedInfo.feedVersion()))
                        .field(text(feedInfo.feedContactEmail()))
                        .field(text(feedInfo.feedContactUrl()))
                        .end());
    }

    private <T> void copy(List<T> entities, CopyManager cm, String sql, RowWriter<T> rowWriter)
            throws SQLException, IOException {
        var pipedIn = new PipedInputStream(PIPE_BUFFER_SIZE);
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

    private static final class RowBuilder {
        private final Writer writer;
        private boolean first = true;

        RowBuilder(Writer writer) {
            this.writer = writer;
        }

        RowBuilder field(String value) throws IOException {
            if (!first) writer.write('\t');
            writer.write(value);
            first = false;
            return this;
        }

        void end() throws IOException {
            writer.write('\n');
        }

    }

}
