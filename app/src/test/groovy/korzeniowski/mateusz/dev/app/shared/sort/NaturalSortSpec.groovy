package korzeniowski.mateusz.dev.app.shared.sort

import spock.lang.Specification
import spock.lang.Subject


class NaturalSortSpec extends Specification {
    @Subject
    Comparator<String> comparator = NaturalSort.comparator()

    def "should order purely numeric strings by value not lexicographically"() {
        expect:
        comparator.compare("9", "10") < 0
        comparator.compare("10", "18") < 0
        comparator.compare("10", "9") > 0
    }

    def "should order mixed alphanumeric strings naturally"() {
        given:
        def input = ["10A", "G2", "18", "9", "10"]

        when:
        def sorted = input.sort(false, comparator)

        then:
        sorted == ["9", "10", "10A", "18", "G2"]
    }

    def "should place string with same numeric prefix before string with suffix"() {
        expect:
        comparator.compare("10", "10A") < 0
        comparator.compare("10A", "10") > 0
    }

    def "should differentiate suffixes after equal numeric prefix"() {
        expect:
        comparator.compare("10A", "10B") < 0
        comparator.compare("10B", "10A") > 0
    }

    def "should compare case-insensitively"() {
        expect:
        comparator.compare("10a", "10A") == 0
        comparator.compare("abc", "ABC") == 0
    }

    def "should return zero for equal strings"() {
        expect:
        comparator.compare("10A", "10A") == 0
        comparator.compare("9", "9") == 0
    }

    def "should treat numeric strings with leading zeros as equal in value"() {
        expect:
        comparator.compare("010", "10") == 0
    }

    def "should treat null as empty string"() {
        expect:
        comparator.compare(null, "9") < 0
        comparator.compare("9", null) > 0
        comparator.compare(null, null) == 0
    }

}
