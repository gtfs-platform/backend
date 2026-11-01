package korzeniowski.mateusz.dev.app.gtfsimport

import korzeniowski.mateusz.dev.app.gtfsimport.GtfsStaticImportServiceImpl

import static korzeniowski.mateusz.dev.app.feed.DownloadedFileTestFixtures.DOWNLOADED_FILE_WITH_CACHING_HEADERS
import static korzeniowski.mateusz.dev.app.feed.DownloadedFileTestFixtures.ETAG
import static korzeniowski.mateusz.dev.app.feed.DownloadedFileTestFixtures.LAST_MODIFIED
import static korzeniowski.mateusz.dev.app.gtfsimport.state.GtfsImportStateTestFixtures.LAST_IMPORT
import static korzeniowski.mateusz.dev.app.gtfsimport.loader.GtfsStaticDataTestFixtures.COMPLETE_FEED

import korzeniowski.mateusz.dev.app.feed.FileDownloader
import korzeniowski.mateusz.dev.app.feed.RestClientProperties
import korzeniowski.mateusz.dev.app.gtfsimport.loader.GtfsBulkLoader
import korzeniowski.mateusz.dev.app.gtfsimport.state.GtfsImportStateRepository
import korzeniowski.mateusz.dev.app.gtfsimport.parser.GtfsStaticParser
import spock.lang.Specification
import spock.lang.Subject

class GtfsStaticImportServiceImplSpec extends Specification {

    static final String FEED_PATH = "/gtfs/static.zip"

    def fileDownloader = Mock(FileDownloader)
    def properties = new RestClientProperties("http://example.com", new RestClientProperties.Feeds(FEED_PATH, null, null, null))
    def parser = Mock(GtfsStaticParser)
    def gtfsBulkLoader = Mock(GtfsBulkLoader)
    def importStateRepository = Mock(GtfsImportStateRepository)

    @Subject
    def underTest = new GtfsStaticImportServiceImpl(
        fileDownloader, properties, parser, gtfsBulkLoader, importStateRepository
    )

    def "should skip import when feed has not changed"() {
        given:
        importStateRepository.findByFeedPath(FEED_PATH) >> Optional.of(LAST_IMPORT)
        fileDownloader.downloadIfModified(FEED_PATH, LAST_IMPORT.etag(), LAST_IMPORT.lastModified()) >> Optional.empty()

        when:
        underTest.importStaticFeed()

        then:
        0 * parser._
        0 * gtfsBulkLoader._
        0 * importStateRepository.upsert(*_)
    }

    def "should download parse and load when feed has changed"() {
        given:
        importStateRepository.findByFeedPath(FEED_PATH) >> Optional.of(LAST_IMPORT)
        fileDownloader.downloadIfModified(FEED_PATH, LAST_IMPORT.etag(), LAST_IMPORT.lastModified()) >> Optional.of(DOWNLOADED_FILE_WITH_CACHING_HEADERS)

        when:
        underTest.importStaticFeed()

        then:
        1 * importStateRepository.upsert(FEED_PATH, ETAG, LAST_MODIFIED)

        then:
        1 * parser.parse(DOWNLOADED_FILE_WITH_CACHING_HEADERS.bytes()) >> COMPLETE_FEED

        then:
        1 * gtfsBulkLoader.replace(COMPLETE_FEED)
    }

    def "should pass null etag and last modified when no previous import state exists"() {
        given:
        importStateRepository.findByFeedPath(FEED_PATH) >> Optional.empty()
        parser.parse(DOWNLOADED_FILE_WITH_CACHING_HEADERS.bytes()) >> COMPLETE_FEED

        when:
        underTest.importStaticFeed()

        then:
        1 * fileDownloader.downloadIfModified(FEED_PATH, null, null) >> Optional.of(DOWNLOADED_FILE_WITH_CACHING_HEADERS)
    }

}
