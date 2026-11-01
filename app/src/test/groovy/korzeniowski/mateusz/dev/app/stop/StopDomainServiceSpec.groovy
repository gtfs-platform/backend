package korzeniowski.mateusz.dev.app.stop

import korzeniowski.mateusz.dev.app.shared.sort.SortDirection
import korzeniowski.mateusz.dev.app.shared.sort.SortSpec
import korzeniowski.mateusz.dev.app.stop.domain.StopTestFixtures
import spock.lang.Shared
import spock.lang.Specification
import spock.lang.Subject

import java.text.Collator

class StopDomainServiceSpec extends Specification {
    @Subject
    StopDomainService underTest = new StopDomainService(Collator.getInstance(new Locale("pl", "PL")))

    @Shared
    def sortByNameAsc = new SortSpec<>(StopSortField.NAME, SortDirection.ASC)

    def stops = [StopTestFixtures.MANUFAKTURA, StopTestFixtures.PIOTRKOWSKA_CENTRUM, StopTestFixtures.LODZ_FABRYCZNA]

    def "should return all stops when filter is empty"() {
        when:
        def result = underTest.find(stops, StopFilterTestFixtures.EMPTY, sortByNameAsc, 0, 20)

        then:
        result.total() == 3
        result.content().size() == 3
    }

    def "should return only matching stops when filter has name query"() {
        when:
        def result = underTest.find(stops, StopFilterTestFixtures.BY_NAME_MATCHING, sortByNameAsc, 0, 20)

        then:
        result.total() == 1
        result.content().first() == StopTestFixtures.MANUFAKTURA
    }

    def "should return empty list when filter matches nothing"() {
        when:
        def result = underTest.find(stops, StopFilterTestFixtures.BY_NAME_NOT_MATCHING, sortByNameAsc, 0, 20)

        then:
        result.total() == 0
        result.content().isEmpty()
    }

    def "should filter case insensitively"() {
        given:
        def filter = new StopFilter("manufaktura")

        when:
        def result = underTest.find(stops, filter, sortByNameAsc, 0, 20)

        then:
        result.total() == 1
        result.content().first() == StopTestFixtures.MANUFAKTURA
    }

    def "should sort by name ascending"() {
        when:
        def result = underTest.find(stops, StopFilterTestFixtures.EMPTY, sortByNameAsc, 0, 20)

        then:
        result.content()*.name() == ["Łódź Fabryczna", "Manufaktura", "Piotrkowska Centrum"]
    }

    def "should sort by name descending"() {
        given:
        def sort = new SortSpec<>(StopSortField.NAME, SortDirection.DESC)

        when:
        def result = underTest.find(stops, StopFilterTestFixtures.EMPTY, sort, 0, 20)

        then:
        result.content()*.name() == ["Piotrkowska Centrum", "Manufaktura", "Łódź Fabryczna"]
    }

    def "should sort by code ascending"() {
        given:
        def sort = new SortSpec<>(StopSortField.CODE, SortDirection.ASC)

        when:
        def result = underTest.find(stops, StopFilterTestFixtures.EMPTY, sort, 0, 20)

        then:
        result.content()*.code() == ["0001", "0002", "0003"]
    }

    def "should default to name sort when sortBy is null"() {
        given:
        def sort = new SortSpec<>(null, SortDirection.ASC)

        when:
        def result = underTest.find(stops, StopFilterTestFixtures.EMPTY, sort as SortSpec<StopSortField>, 0, 20)

        then:
        result.content()*.name() == ["Łódź Fabryczna", "Manufaktura", "Piotrkowska Centrum"]
    }

    def "should return correct page content and total"() {
        when:
        def result = underTest.find(stops, StopFilterTestFixtures.EMPTY, sortByNameAsc, page, size)

        then:
        result.total() == 3
        result.content()*.name() == expectedNames

        where:
        page | size | expectedNames
        0    | 2    | ["Łódź Fabryczna", "Manufaktura"]
        1    | 2    | ["Piotrkowska Centrum"]
        0    | 1    | ["Łódź Fabryczna"]
    }

    def "should return empty page when stop collection is empty"() {
        when:
        def result = underTest.find([], StopFilterTestFixtures.EMPTY, sortByNameAsc, 0, 20)

        then:
        result.total() == 0
        result.content().isEmpty()
    }

}
