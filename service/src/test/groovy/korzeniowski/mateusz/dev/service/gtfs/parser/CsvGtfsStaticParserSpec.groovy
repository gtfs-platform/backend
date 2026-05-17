package korzeniowski.mateusz.dev.service.gtfs.parser

import korzeniowski.mateusz.dev.infrastructure.gtfs.entity.AgencyEntity
import korzeniowski.mateusz.dev.infrastructure.gtfs.entity.CalendarEntity
import korzeniowski.mateusz.dev.infrastructure.gtfs.entity.StopTimeEntity
import spock.lang.Specification
import spock.lang.Subject

import java.nio.charset.StandardCharsets
import java.time.Duration
import java.time.LocalDate
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

class CsvGtfsStaticParserSpec extends Specification {

    @Subject
    def underTest = new CsvGtfsStaticParser()

    def "should parse agency entries from zip"() {
        given:
        def zip = buildZip([
            "agency.txt": csvContent(
                "agency_id,agency_name,agency_url,agency_timezone,agency_lang,agency_phone,agency_fare_url,agency_email",
                "MPK,MPK Łódź,http://mpk.lodz.pl,Europe/Warsaw,pl,,,"
            )
        ])

        when:
        def result = underTest.parse(zip)

        then:
        result.agencies() == [new AgencyEntity("MPK", "MPK Łódź", "http://mpk.lodz.pl", "Europe/Warsaw", "pl", null, null, null)]
    }

    def "should parse stop time entries with time and numeric values"() {
        given:
        def zip = buildZip([
            "stop_times.txt": csvContent(
                "trip_id,arrival_time,departure_time,stop_id,stop_sequence,stop_headsign,pickup_type,drop_off_type,shape_dist_traveled,timepoint",
                "T1,08:30:00,08:31:00,S1,1,,0,0,1.5,1"
            )
        ])

        when:
        def result = underTest.parse(zip)

        then:
        result.stopTimes() == [new StopTimeEntity(
            "T1",
            Duration.ofSeconds(30600),
            Duration.ofSeconds(30660),
            "S1",
            1,
            null,
            0 as short,
            0 as short,
            1.5d,
            1 as short
        )]
    }

    def "should parse calendar entries with boolean and date values"() {
        given:
        def zip = buildZip([
            "calendar.txt": csvContent(
                "service_id,monday,tuesday,wednesday,thursday,friday,saturday,sunday,start_date,end_date",
                "WK,1,1,1,1,1,0,0,20250101,20251231"
            )
        ])

        when:
        def result = underTest.parse(zip)

        then:
        result.calendars() == [new CalendarEntity(
            "WK", true, true, true, true, true, false, false,
            LocalDate.of(2025, 1, 1),
            LocalDate.of(2025, 12, 31)
        )]
    }

    def "should ignore unknown zip entries"() {
        given:
        def zip = buildZip([
            "unknown.txt": csvContent("col1,col2", "val1,val2"),
            "agency.txt": csvContent(
                "agency_id,agency_name,agency_url,agency_timezone,agency_lang,agency_phone,agency_fare_url,agency_email",
                "MPK,MPK Łódź,http://mpk.lodz.pl,Europe/Warsaw,pl,,,"
            )
        ])

        when:
        def result = underTest.parse(zip)

        then:
        result.agencies().size() == 1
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
        def zip = buildZip([
            "agency.txt": withBom(csvContent(
                "agency_id,agency_name,agency_url,agency_timezone,agency_lang,agency_phone,agency_fare_url,agency_email",
                "MPK,MPK Łódź,http://mpk.lodz.pl,Europe/Warsaw,pl,,,"
            ))
        ])

        when:
        def result = underTest.parse(zip)

        then:
        result.agencies() == [new AgencyEntity("MPK", "MPK Łódź", "http://mpk.lodz.pl", "Europe/Warsaw", "pl", null, null, null)]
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
