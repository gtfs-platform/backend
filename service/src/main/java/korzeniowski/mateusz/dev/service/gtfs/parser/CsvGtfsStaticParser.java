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
import korzeniowski.mateusz.dev.infrastructure.gtfs.loader.GtfsStaticData;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVRecord;
import org.springframework.stereotype.Component;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Function;
import java.util.zip.ZipInputStream;

import static korzeniowski.mateusz.dev.service.gtfs.parser.GtfsValueParser.*;

@Component
public class CsvGtfsStaticParser implements GtfsStaticParser {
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
                    default -> {
                    }
                }
                entry = zip.getNextEntry();
            }
        } catch (IOException exception) {
            throw new RuntimeException("Failed to parse GTFS zip", exception);
        }

        return new GtfsStaticData(agencies, routes, trips, stops, stopTimes, calendars, calendarDates, shapes, feedInfos);
    }

    private List<AgencyEntity> parseAgencies(byte[] bytes) throws IOException {
        return parseAll(bytes, row -> new AgencyEntity(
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

    private List<RouteEntity> parseRoutes(byte[] bytes) throws IOException {
        return parseAll(bytes, row -> new RouteEntity(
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

    private List<TripEntity> parseTrips(byte[] bytes) throws IOException {
        return parseAll(bytes, row -> new TripEntity(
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

    private List<StopEntity> parseStops(byte[] bytes) throws IOException {
        return parseAll(bytes, row -> new StopEntity(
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

    private List<StopTimeEntity> parseStopTimes(byte[] bytes) throws IOException {
        return parseAll(bytes, row -> new StopTimeEntity(
                row.get("trip_id"),
                parseTime(row.get("arrival_time")),
                parseTime(row.get("departure_time")),
                row.get("stop_id"),
                parseInteger(row.get("stop_sequence")),
                nullIfBlank(row.get("stop_headsign")),
                parseShort(row.get("pickup_type")),
                parseShort(row.get("drop_off_type")),
                parseDouble(row.get("shape_dist_traveled")),
                parseShort(row.get("timepoint"))
        ));
    }

    private List<CalendarEntity> parseCalendars(byte[] bytes) throws IOException {
        return parseAll(bytes, row -> new CalendarEntity(
                row.get("service_id"),
                parseBool(row.get("monday")),
                parseBool(row.get("tuesday")),
                parseBool(row.get("wednesday")),
                parseBool(row.get("thursday")),
                parseBool(row.get("friday")),
                parseBool(row.get("saturday")),
                parseBool(row.get("sunday")),
                parseDate(row.get("start_date")),
                parseDate(row.get("end_date"))
        ));
    }

    private List<CalendarDateEntity> parseCalendarDates(byte[] bytes) throws IOException {
        return parseAll(bytes, row -> new CalendarDateEntity(
                row.get("service_id"),
                parseDate(row.get("date")),
                parseShort(row.get("exception_type"))
        ));
    }

    private List<ShapeEntity> parseShapes(byte[] bytes) throws IOException {
        return parseAll(bytes, row -> new ShapeEntity(
                row.get("shape_id"),
                parseDouble(row.get("shape_pt_lat")),
                parseDouble(row.get("shape_pt_lon")),
                parseInteger(row.get("shape_pt_sequence")),
                parseDouble(row.get("shape_dist_traveled"))
        ));
    }

    private List<FeedInfoEntity> parseFeedInfos(byte[] bytes) throws IOException {
        return parseAll(bytes, row -> new FeedInfoEntity(
                row.get("feed_publisher_name"),
                row.get("feed_publisher_url"),
                row.get("feed_lang"),
                parseDate(row.get("feed_start_date")),
                parseDate(row.get("feed_end_date")),
                nullIfBlank(row.get("feed_version")),
                nullIfBlank(row.get("feed_contact_email")),
                nullIfBlank(row.get("feed_contact_url"))
        ));
    }

    private <T> List<T> parseAll(byte[] bytes, Function<CSVRecord, T> mapper) throws IOException {
        try (var csvParser = GTFS_FORMAT.parse(new InputStreamReader(
                new ByteArrayInputStream(stripBom(bytes)), StandardCharsets.UTF_8))) {
            var results = new ArrayList<T>();
            for (CSVRecord row : csvParser) {
                results.add(mapper.apply(row));
            }
            return results;
        }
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

}
