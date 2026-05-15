package korzeniowski.mateusz.dev.service.gtfs.parser;

import korzeniowski.mateusz.dev.infrastructure.gtfs.entity.AgencyEntity;
import korzeniowski.mateusz.dev.infrastructure.gtfs.entity.CalendarDateEntity;
import korzeniowski.mateusz.dev.infrastructure.gtfs.entity.CalendarEntity;
import korzeniowski.mateusz.dev.infrastructure.gtfs.entity.FeedInfoEntity;
import korzeniowski.mateusz.dev.infrastructure.gtfs.entity.RouteEntity;
import korzeniowski.mateusz.dev.infrastructure.gtfs.entity.ShapeEntity;
import korzeniowski.mateusz.dev.infrastructure.gtfs.entity.StopEntity;
import korzeniowski.mateusz.dev.infrastructure.gtfs.entity.StopTimeEntity;
import korzeniowski.mateusz.dev.infrastructure.gtfs.entity.TripEntity;
import korzeniowski.mateusz.dev.service.gtfs.GtfsStaticData;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVRecord;
import org.springframework.stereotype.Component;

import java.io.ByteArrayInputStream;
import java.util.Arrays;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.ZipInputStream;

@Component
public class CsvGtfsStaticParser implements GtfsStaticParser {
    private static final DateTimeFormatter GTFS_DATE_FORMAT = DateTimeFormatter.BASIC_ISO_DATE;
    private static final CSVFormat GTFS_FORMAT = CSVFormat.DEFAULT.builder()
            .setHeader()
            .setSkipHeaderRecord(true)
            .setIgnoreEmptyLines(true)
            .setTrim(true)
            .build();

    @Override
    public GtfsStaticData parse(byte[] zipBytes) {
        List<AgencyEntity> agencies = List.of();
        List<RouteEntity> routes = List.of();
        List<TripEntity> trips = List.of();
        List<StopEntity> stops = List.of();
        List<StopTimeEntity> stopTimes = List.of();
        List<CalendarEntity> calendars = List.of();
        List<CalendarDateEntity> calendarDates = List.of();
        List<ShapeEntity> shapes = List.of();
        List<FeedInfoEntity> feedInfos = List.of();

        try (var zip = new ZipInputStream(new ByteArrayInputStream(zipBytes))) {
            var entry = zip.getNextEntry();
            while (entry != null) {
                var entryBytes = zip.readAllBytes();
                switch (entry.getName()) {
                    case "agency.txt" -> agencies = parseAgencies(entryBytes);
                    case "routes.txt" -> routes = parseRoutes(entryBytes);
                    case "trips.txt" -> trips = parseTrips(entryBytes);
                    case "stops.txt" -> stops = parseStops(entryBytes);
                    case "stop_times.txt" -> stopTimes = parseStopTimes(entryBytes);
                    case "calendar.txt" -> calendars = parseCalendars(entryBytes);
                    case "calendar_dates.txt" -> calendarDates = parseCalendarDates(entryBytes);
                    case "shapes.txt" -> shapes = parseShapes(entryBytes);
                    case "feed_info.txt" -> feedInfos = parseFeedInfos(entryBytes);
                    default -> { }
                }
                entry = zip.getNextEntry();
            }
        } catch (IOException exception) {
            throw new RuntimeException("Failed to parse GTFS zip", exception);
        }

        return new GtfsStaticData(agencies, routes, trips, stops, stopTimes, calendars, calendarDates, shapes, feedInfos);
    }

    private List<AgencyEntity> parseAgencies(byte[] bytes) throws IOException {
        var results = new ArrayList<AgencyEntity>();
        for (CSVRecord row : records(bytes)) {
            results.add(new AgencyEntity(
                    row.get("agency_id"),
                    row.get("agency_name"),
                    row.get("agency_url"),
                    row.get("agency_timezone"),
                    nullIfBlank(row.get("agency_lang")),
                    nullIfBlank(row.get("agency_phone")),
                    nullIfBlank(row.get("agency_fare_url")),
                    nullIfBlank(row.get("agency_email"))
            ));
        }
        return results;
    }

    private List<RouteEntity> parseRoutes(byte[] bytes) throws IOException {
        var results = new ArrayList<RouteEntity>();
        for (CSVRecord row : records(bytes)) {
            results.add(new RouteEntity(
                    row.get("route_id"),
                    nullIfBlank(row.get("agency_id")),
                    nullIfBlank(row.get("route_short_name")),
                    nullIfBlank(row.get("route_long_name")),
                    nullIfBlank(row.get("route_desc")),
                    parseShort(row.get("route_type")),
                    nullIfBlank(row.get("route_url")),
                    nullIfBlank(row.get("route_color")),
                    nullIfBlank(row.get("route_text_color")),
                    parseInteger(row.get("route_sort_order")),
                    parseShort(row.get("continuous_pickup")),
                    parseShort(row.get("continuous_drop_off"))
            ));
        }
        return results;
    }

    private List<TripEntity> parseTrips(byte[] bytes) throws IOException {
        var results = new ArrayList<TripEntity>();
        for (CSVRecord row : records(bytes)) {
            results.add(new TripEntity(
                    row.get("route_id"),
                    row.get("service_id"),
                    row.get("trip_id"),
                    nullIfBlank(row.get("trip_headsign")),
                    nullIfBlank(row.get("trip_short_name")),
                    parseShort(row.get("direction_id")),
                    nullIfBlank(row.get("block_id")),
                    nullIfBlank(row.get("shape_id")),
                    parseShort(row.get("wheelchair_accessible")),
                    parseShort(row.get("bikes_allowed"))
            ));
        }
        return results;
    }

    private List<StopEntity> parseStops(byte[] bytes) throws IOException {
        var results = new ArrayList<StopEntity>();
        for (CSVRecord row : records(bytes)) {
            results.add(new StopEntity(
                    row.get("stop_id"),
                    nullIfBlank(row.get("stop_code")),
                    nullIfBlank(row.get("stop_name")),
                    nullIfBlank(row.get("stop_desc")),
                    parseDouble(row.get("stop_lat")),
                    parseDouble(row.get("stop_lon")),
                    nullIfBlank(row.get("zone_id")),
                    nullIfBlank(row.get("stop_url")),
                    parseShort(row.get("location_type")),
                    nullIfBlank(row.get("parent_station")),
                    nullIfBlank(row.get("stop_timezone")),
                    parseShort(row.get("wheelchair_boarding"))
            ));
        }
        return results;
    }

    private List<StopTimeEntity> parseStopTimes(byte[] bytes) throws IOException {
        var results = new ArrayList<StopTimeEntity>();
        for (CSVRecord row : records(bytes)) {
            results.add(new StopTimeEntity(
                    row.get("trip_id"),
                    parseGtfsTime(row.get("arrival_time")),
                    parseGtfsTime(row.get("departure_time")),
                    row.get("stop_id"),
                    parseInteger(row.get("stop_sequence")),
                    nullIfBlank(row.get("stop_headsign")),
                    parseShort(row.get("pickup_type")),
                    parseShort(row.get("drop_off_type")),
                    parseDouble(row.get("shape_dist_traveled")),
                    parseShort(row.get("timepoint"))
            ));
        }
        return results;
    }

    private List<CalendarEntity> parseCalendars(byte[] bytes) throws IOException {
        var results = new ArrayList<CalendarEntity>();
        for (CSVRecord row : records(bytes)) {
            results.add(new CalendarEntity(
                    row.get("service_id"),
                    parseGtfsBool(row.get("monday")),
                    parseGtfsBool(row.get("tuesday")),
                    parseGtfsBool(row.get("wednesday")),
                    parseGtfsBool(row.get("thursday")),
                    parseGtfsBool(row.get("friday")),
                    parseGtfsBool(row.get("saturday")),
                    parseGtfsBool(row.get("sunday")),
                    parseGtfsDate(row.get("start_date")),
                    parseGtfsDate(row.get("end_date"))
            ));
        }
        return results;
    }

    private List<CalendarDateEntity> parseCalendarDates(byte[] bytes) throws IOException {
        var results = new ArrayList<CalendarDateEntity>();
        for (CSVRecord row : records(bytes)) {
            results.add(new CalendarDateEntity(
                    row.get("service_id"),
                    parseGtfsDate(row.get("date")),
                    parseShort(row.get("exception_type"))
            ));
        }
        return results;
    }

    private List<ShapeEntity> parseShapes(byte[] bytes) throws IOException {
        var results = new ArrayList<ShapeEntity>();
        for (CSVRecord row : records(bytes)) {
            results.add(new ShapeEntity(
                    row.get("shape_id"),
                    parseDouble(row.get("shape_pt_lat")),
                    parseDouble(row.get("shape_pt_lon")),
                    parseInteger(row.get("shape_pt_sequence")),
                    parseDouble(row.get("shape_dist_traveled"))
            ));
        }
        return results;
    }

    private List<FeedInfoEntity> parseFeedInfos(byte[] bytes) throws IOException {
        var results = new ArrayList<FeedInfoEntity>();
        for (CSVRecord row : records(bytes)) {
            results.add(new FeedInfoEntity(
                    row.get("feed_publisher_name"),
                    row.get("feed_publisher_url"),
                    row.get("feed_lang"),
                    parseGtfsDate(row.get("feed_start_date")),
                    parseGtfsDate(row.get("feed_end_date")),
                    nullIfBlank(row.get("feed_version")),
                    nullIfBlank(row.get("feed_contact_email")),
                    nullIfBlank(row.get("feed_contact_url"))
            ));
        }
        return results;
    }

    private Iterable<CSVRecord> records(byte[] bytes) throws IOException {
        return GTFS_FORMAT.parse(new InputStreamReader(new ByteArrayInputStream(stripBom(bytes)), StandardCharsets.UTF_8));
    }

    private static byte[] stripBom(byte[] bytes) {
        if (bytes.length >= 3
                && (bytes[0] & 0xFF) == 0xEF
                && (bytes[1] & 0xFF) == 0xBB
                && (bytes[2] & 0xFF) == 0xBF) {
            return Arrays.copyOfRange(bytes, 3, bytes.length);
        }
        return bytes;
    }

    private static Duration parseGtfsTime(String value) {
        var parts = value.split(":");
        long totalSeconds = Long.parseLong(parts[0]) * 3600 + Long.parseLong(parts[1]) * 60 + Long.parseLong(parts[2]);
        return Duration.ofSeconds(totalSeconds);
    }

    private static LocalDate parseGtfsDate(String value) {
        return nullIfBlank(value) != null ? LocalDate.parse(value, GTFS_DATE_FORMAT) : null;
    }

    private static boolean parseGtfsBool(String value) {
        return "1".equals(value);
    }

    private static Short parseShort(String value) {
        return nullIfBlank(value) != null ? Short.parseShort(value) : null;
    }

    private static Integer parseInteger(String value) {
        return nullIfBlank(value) != null ? Integer.parseInt(value) : null;
    }

    private static Double parseDouble(String value) {
        return nullIfBlank(value) != null ? Double.parseDouble(value) : null;
    }

    private static String nullIfBlank(String value) {
        return value != null && !value.isBlank() ? value : null;
    }
}
