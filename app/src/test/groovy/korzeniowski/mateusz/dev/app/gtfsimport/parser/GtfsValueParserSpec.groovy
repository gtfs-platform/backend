package korzeniowski.mateusz.dev.app.gtfsimport.parser

import spock.lang.Specification
import spock.lang.Subject

import java.time.Duration
import java.time.LocalDate

class GtfsValueParserSpec extends Specification {

    @Subject
    def underTest = GtfsValueParser

    def "should parse standard time into duration"() {
        expect:
        underTest.parseTime("08:30:00") == Duration.ofHours(8).plusMinutes(30)
    }

    def "should parse time exceeding 24 hours"() {
        expect:
        underTest.parseTime("25:10:30") == Duration.ofHours(25).plusMinutes(10).plusSeconds(30)
    }

    def "should parse midnight as zero duration"() {
        expect:
        underTest.parseTime("00:00:00") == Duration.ZERO
    }

    def "should parse date in GTFS basic ISO format"() {
        expect:
        underTest.parseDate("20250601") == LocalDate.of(2025, 6, 1)
    }

    def "should return null when date is blank"() {
        expect:
        underTest.parseDate("") == null
    }

    def "should return null when date is null"() {
        expect:
        underTest.parseDate(null) == null
    }

    def "should parse '1' as true"() {
        expect:
        underTest.parseBool("1")
    }

    def "should parse '0' as false"() {
        expect:
        !underTest.parseBool("0")
    }

    def "should parse non-'1' value as false"() {
        expect:
        !underTest.parseBool("yes")
    }

    def "should parse valid short"() {
        expect:
        underTest.parseShort("3") == (short) 3
    }

    def "should return null when short is blank"() {
        expect:
        underTest.parseShort("") == null
    }

    def "should return null when short is null"() {
        expect:
        underTest.parseShort(null) == null
    }

    def "should parse valid integer"() {
        expect:
        underTest.parseInteger("42") == 42
    }

    def "should return null when integer is blank"() {
        expect:
        underTest.parseInteger("") == null
    }

    def "should parse valid double"() {
        expect:
        underTest.parseDouble("51.759") == 51.759d
    }

    def "should return null when double is blank"() {
        expect:
        underTest.parseDouble("") == null
    }

    def "should return value when not blank"() {
        expect:
        underTest.nullIfBlank("hello") == "hello"
    }

    def "should return null when value is blank"() {
        expect:
        underTest.nullIfBlank("   ") == null
    }

    def "should return null when value is empty"() {
        expect:
        underTest.nullIfBlank("") == null
    }

    def "should return null when value is null"() {
        expect:
        underTest.nullIfBlank(null) == null
    }

}
