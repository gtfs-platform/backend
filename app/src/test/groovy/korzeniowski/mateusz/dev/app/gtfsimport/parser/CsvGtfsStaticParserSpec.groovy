package korzeniowski.mateusz.dev.app.gtfsimport.parser

import spock.lang.Specification
import spock.lang.Subject

import java.nio.charset.StandardCharsets
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

import static korzeniowski.mateusz.dev.app.gtfsimport.entity.AgencyEntityTestFixtures.MPK_LODZ
import static korzeniowski.mateusz.dev.app.gtfsimport.entity.CalendarDateEntityTestFixtures.WEEKDAYS_ADDED_ON_MAY_DAY
import static korzeniowski.mateusz.dev.app.gtfsimport.entity.CalendarEntityTestFixtures.WEEKDAYS
import static korzeniowski.mateusz.dev.app.gtfsimport.entity.FeedInfoEntityTestFixtures.MPK_LODZ_FEED_INFO
import static korzeniowski.mateusz.dev.app.gtfsimport.entity.RouteEntityTestFixtures.TRAM_1
import static korzeniowski.mateusz.dev.app.gtfsimport.entity.ShapeEntityTestFixtures.TRAM_1_SHAPE_START
import static korzeniowski.mateusz.dev.app.gtfsimport.entity.StopEntityTestFixtures.MANUFAKTURA
import static korzeniowski.mateusz.dev.app.gtfsimport.entity.StopTimeEntityTestFixtures.TRAM_1_TO_HELENOWEK_AT_MANUFAKTURA
import static korzeniowski.mateusz.dev.app.gtfsimport.entity.TripEntityTestFixtures.TRAM_1_TO_HELENOWEK

class CsvGtfsStaticParserSpec extends Specification {

    private static final byte[] AGENCY_CSV = csvContent(
        "agency_id,agency_name,agency_url,agency_timezone,agency_lang,agency_phone,agency_fare_url,agency_email",
        "MPK,MPK Łódź,http://mpk.lodz.pl,Europe/Warsaw,pl,,,"
    )

    private static final byte[] ROUTE_CSV = csvContent(
        "route_id,agency_id,route_short_name,route_long_name,route_desc,route_type,route_url,route_color,route_text_color,route_sort_order,continuous_pickup,continuous_drop_off",
        "R1,MPK,1,Helenówek - Chocianowice,,0,,FF0000,FFFFFF,,,"
    )

    private static final byte[] TRIP_CSV = csvContent(
        "route_id,service_id,trip_id,trip_headsign,trip_short_name,direction_id,block_id,shape_id,wheelchair_accessible,bikes_allowed",
        "R1,WK,T1,Helenówek,,0,,SH1,,"
    )

    private static final byte[] STOP_CSV = csvContent(
        "stop_id,stop_code,stop_name,stop_desc,stop_lat,stop_lon,zone_id,stop_url,location_type,parent_station,stop_timezone,wheelchair_boarding",
        "S1,0001,Manufaktura,,51.7769,19.4547,1,,0,,,0"
    )

    private static final byte[] STOP_TIME_CSV = csvContent(
        "trip_id,arrival_time,departure_time,stop_id,stop_sequence,stop_headsign,pickup_type,drop_off_type,shape_dist_traveled,timepoint",
        "T1,08:30:00,08:31:00,S1,1,,0,0,1.5,1"
    )

    private static final byte[] CALENDAR_CSV = csvContent(
        "service_id,monday,tuesday,wednesday,thursday,friday,saturday,sunday,start_date,end_date",
        "WK,1,1,1,1,1,0,0,20250101,20251231"
    )

    private static final byte[] CALENDAR_DATE_CSV = csvContent(
        "service_id,date,exception_type",
        "WK,20250501,1"
    )

    private static final byte[] SHAPE_CSV = csvContent(
        "shape_id,shape_pt_lat,shape_pt_lon,shape_pt_sequence,shape_dist_traveled",
        "SH1,51.7769,19.4547,1,0.0"
    )

    private static final byte[] FEED_INFO_CSV = csvContent(
        "feed_publisher_name,feed_publisher_url,feed_lang,feed_start_date,feed_end_date,feed_version,feed_contact_email,feed_contact_url",
        "MPK Łódź,http://mpk.lodz.pl,pl,20250101,20251231,1.0,,"
    )

    @Subject
    def underTest = new CsvGtfsStaticParser()

    def "should parse agency entries from zip"() {
        given:
        def zip = buildZip(["agency.txt": AGENCY_CSV])

        when:
        def result = underTest.parse(zip)

        then:
        result.agencies() == [MPK_LODZ]
    }

    def "should parse route entries from zip"() {
        given:
        def zip = buildZip(["routes.txt": ROUTE_CSV])

        when:
        def result = underTest.parse(zip)

        then:
        result.routes() == [TRAM_1]
    }

    def "should parse trip entries from zip"() {
        given:
        def zip = buildZip(["trips.txt": TRIP_CSV])

        when:
        def result = underTest.parse(zip)

        then:
        result.trips() == [TRAM_1_TO_HELENOWEK]
    }

    def "should parse stop entries from zip"() {
        given:
        def zip = buildZip(["stops.txt": STOP_CSV])

        when:
        def result = underTest.parse(zip)

        then:
        result.stops() == [MANUFAKTURA]
    }

    def "should parse stop time entries from zip"() {
        given:
        def zip = buildZip(["stop_times.txt": STOP_TIME_CSV])

        when:
        def result = underTest.parse(zip)

        then:
        result.stopTimes() == [TRAM_1_TO_HELENOWEK_AT_MANUFAKTURA]
    }

    def "should parse calendar entries from zip"() {
        given:
        def zip = buildZip(["calendar.txt": CALENDAR_CSV])

        when:
        def result = underTest.parse(zip)

        then:
        result.calendars() == [WEEKDAYS]
    }

    def "should parse calendar date entries from zip"() {
        given:
        def zip = buildZip(["calendar_dates.txt": CALENDAR_DATE_CSV])

        when:
        def result = underTest.parse(zip)

        then:
        result.calendarDates() == [WEEKDAYS_ADDED_ON_MAY_DAY]
    }

    def "should parse shape entries from zip"() {
        given:
        def zip = buildZip(["shapes.txt": SHAPE_CSV])

        when:
        def result = underTest.parse(zip)

        then:
        result.shapes() == [TRAM_1_SHAPE_START]
    }

    def "should parse feed info entries from zip"() {
        given:
        def zip = buildZip(["feed_info.txt": FEED_INFO_CSV])

        when:
        def result = underTest.parse(zip)

        then:
        result.feedInfos() == [MPK_LODZ_FEED_INFO]
    }

    def "should ignore unknown zip entries"() {
        given:
        def zip = buildZip([
            "unknown.txt": csvContent("col1,col2", "val1,val2"),
            "agency.txt" : AGENCY_CSV
        ])

        when:
        def result = underTest.parse(zip)

        then:
        result.agencies() == [MPK_LODZ]
    }

    def "should return empty lists for empty zip"() {
        given:
        def zip = buildZip([:])

        when:
        def result = underTest.parse(zip)

        then:
        result.agencies().empty
        result.routes().empty
        result.trips().empty
        result.stops().empty
        result.stopTimes().empty
        result.calendars().empty
        result.calendarDates().empty
        result.shapes().empty
        result.feedInfos().empty
    }

    def "should handle BOM-prefixed csv content"() {
        given:
        def zip = buildZip(["agency.txt": withBom(AGENCY_CSV)])

        when:
        def result = underTest.parse(zip)

        then:
        result.agencies() == [MPK_LODZ]
    }

    private static byte[] buildZip(Map<String, byte[]> entries) {
        def buffer = new ByteArrayOutputStream()
        def zipStream = new ZipOutputStream(buffer)
        entries.each { name, content ->
            zipStream.putNextEntry(new ZipEntry(name))
            zipStream.write(content)
            zipStream.closeEntry()
        }
        zipStream.close()
        buffer.toByteArray()
    }

    private static byte[] csvContent(String... lines) {
        lines.join("\n").getBytes(StandardCharsets.UTF_8)
    }

    private static byte[] withBom(byte[] content) {
        new ByteArrayOutputStream().tap {
            write([0xEF, 0xBB, 0xBF] as byte[])
            write(content)
        }.toByteArray()
    }

}
