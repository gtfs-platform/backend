package korzeniowski.mateusz.dev.infrastructure.gtfs.loader

import spock.lang.Specification
import spock.lang.Subject

import java.time.Duration
import java.time.LocalDate

class GtfsCopyFormatSpec extends Specification {
    @Subject
    def underTest = GtfsCopyFormat

    def "should format text value"() {
        expect:
        underTest.text("hello") == "hello"
    }

    def "should return null marker for null text"() {
        expect:
        underTest.text(null) == "\\N"
    }

    def "should escape backslash in text"() {
        expect:
        underTest.text("path\\to") == "path\\\\to"
    }

    def "should escape tab in text"() {
        expect:
        underTest.text("col1\tcol2") == "col1\\tcol2"
    }

    def "should escape newline in text"() {
        expect:
        underTest.text("line1\nline2") == "line1\\nline2"
    }

    def "should escape carriage return in text"() {
        expect:
        underTest.text("line1\rline2") == "line1\\rline2"
    }

    def "should format number value"() {
        expect:
        underTest.number(42) == "42"
    }

    def "should return null marker for null number"() {
        expect:
        underTest.number(null) == "\\N"
    }

    def "should format double number"() {
        expect:
        underTest.number(51.7769d) == "51.7769"
    }

    def "should format true as t"() {
        expect:
        underTest.bool(true) == "t"
    }

    def "should format false as f"() {
        expect:
        underTest.bool(false) == "f"
    }

    def "should return null marker for null boolean"() {
        expect:
        underTest.bool(null) == "\\N"
    }

    def "should format date as ISO string"() {
        expect:
        underTest.date(LocalDate.of(2025, 6, 1)) == "2025-06-01"
    }

    def "should return null marker for null date"() {
        expect:
        underTest.date(null) == "\\N"
    }

    def "should format duration as HH:MM:SS interval"() {
        expect:
        underTest.interval(Duration.ofHours(8).plusMinutes(30)) == "08:30:00"
    }

    def "should format duration exceeding 24 hours"() {
        expect:
        underTest.interval(Duration.ofHours(25).plusMinutes(10).plusSeconds(30)) == "25:10:30"
    }

    def "should return null marker for null duration"() {
        expect:
        underTest.interval(null) == "\\N"
    }

}
