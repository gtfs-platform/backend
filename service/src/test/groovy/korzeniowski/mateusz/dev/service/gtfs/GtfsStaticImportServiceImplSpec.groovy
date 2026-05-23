package korzeniowski.mateusz.dev.service.gtfs

import korzeniowski.mateusz.dev.service.gtfs.download.GtfsStaticImportServiceImpl

import static korzeniowski.mateusz.dev.external.file.DownloadedFileTestFixtures.DOWNLOADED_FILE_1
import static korzeniowski.mateusz.dev.external.file.DownloadedFileTestFixtures.ETAG
import static korzeniowski.mateusz.dev.external.file.DownloadedFileTestFixtures.LAST_MODIFIED
import static korzeniowski.mateusz.dev.infrastructure.gtfs.entity.GtfsImportStateEntityTestFixtures.IMPORT_STATE_1
import static korzeniowski.mateusz.dev.infrastructure.gtfs.loader.GtfsStaticDataTestFixtures.STATIC_DATA_1

import korzeniowski.mateusz.dev.external.file.FileDownloader
import korzeniowski.mateusz.dev.external.web.config.RestClientProperties
import korzeniowski.mateusz.dev.infrastructure.gtfs.loader.GtfsBulkLoader
import korzeniowski.mateusz.dev.infrastructure.gtfs.repository.GtfsImportStateRepository
import korzeniowski.mateusz.dev.service.gtfs.parser.GtfsStaticParser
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
        importStateRepository.findByFeedPath(FEED_PATH) >> Optional.of(IMPORT_STATE_1)
        fileDownloader.downloadIfModified(FEED_PATH, IMPORT_STATE_1.etag(), IMPORT_STATE_1.lastModified()) >> Optional.empty()

        when:
        underTest.importStaticFeed()

        then:
        0 * parser._
        0 * gtfsBulkLoader._
        0 * importStateRepository.upsert(*_)
    }

    def "should download parse and load when feed has changed"() {
        given:
        importStateRepository.findByFeedPath(FEED_PATH) >> Optional.of(IMPORT_STATE_1)
        fileDownloader.downloadIfModified(FEED_PATH, IMPORT_STATE_1.etag(), IMPORT_STATE_1.lastModified()) >> Optional.of(DOWNLOADED_FILE_1)

        when:
        underTest.importStaticFeed()

        then:
        1 * importStateRepository.upsert(FEED_PATH, ETAG, LAST_MODIFIED)

        then:
        1 * parser.parse(DOWNLOADED_FILE_1.bytes()) >> STATIC_DATA_1

        then:
        1 * gtfsBulkLoader.replace(STATIC_DATA_1)
    }

    def "should pass null etag and last modified when no previous import state exists"() {
        given:
        importStateRepository.findByFeedPath(FEED_PATH) >> Optional.empty()
        parser.parse(DOWNLOADED_FILE_1.bytes()) >> STATIC_DATA_1

        when:
        underTest.importStaticFeed()

        then:
        1 * fileDownloader.downloadIfModified(FEED_PATH, null, null) >> Optional.of(DOWNLOADED_FILE_1)
    }

}
