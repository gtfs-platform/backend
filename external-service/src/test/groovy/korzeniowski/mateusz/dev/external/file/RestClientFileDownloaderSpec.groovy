package korzeniowski.mateusz.dev.external.file

import org.springframework.web.util.UriBuilder

import java.util.function.Function

import static korzeniowski.mateusz.dev.external.file.DownloadedFileTestFixtures.BODY
import static korzeniowski.mateusz.dev.external.file.DownloadedFileTestFixtures.ETAG
import static korzeniowski.mateusz.dev.external.file.DownloadedFileTestFixtures.LAST_MODIFIED

import org.springframework.http.HttpHeaders
import org.springframework.http.HttpMethod
import org.springframework.http.ResponseEntity
import org.springframework.web.client.RestClient
import spock.lang.Specification
import spock.lang.Subject

class RestClientFileDownloaderSpec extends Specification {

    def restClient = Stub(RestClient)

    @Subject
    def underTest = new RestClientFileDownloader(restClient)

    def "should return empty when server etag matches provided etag"() {
        given:
        stubHeadRequest(ETAG, LAST_MODIFIED)

        when:
        def result = underTest.downloadIfModified("/feed.zip", ETAG, "different-date")

        then:
        result.isEmpty()
    }

    def "should return empty when server last modified matches provided last modified"() {
        given:
        stubHeadRequest(null, LAST_MODIFIED)

        when:
        def result = underTest.downloadIfModified("/feed.zip", "any-etag", LAST_MODIFIED)

        then:
        result.isEmpty()
    }

    def "should download file when neither etag nor last modified match"() {
        given:
        stubHeadRequest(ETAG, LAST_MODIFIED)
        stubGetRequest(BODY, ETAG, LAST_MODIFIED)

        when:
        def result = underTest.downloadIfModified("/feed.zip", '"different-etag"', "different-date")

        then:
        result.isPresent()
        result.get().bytes() == BODY
        result.get().etag() == ETAG
        result.get().lastModified() == LAST_MODIFIED
    }

    def "should download file when server returns no caching headers"() {
        given:
        stubHeadRequest(null, null)
        stubGetRequest(BODY, ETAG, LAST_MODIFIED)

        when:
        def result = underTest.downloadIfModified("/feed.zip", '"old-etag"', "old-date")

        then:
        result.isPresent()
    }

    def "should return downloaded file with response headers"() {
        given:
        stubGetRequest(BODY, ETAG, LAST_MODIFIED)

        when:
        def result = underTest.download("/feed.zip")

        then:
        result.bytes() == BODY
        result.etag() == ETAG
        result.lastModified() == LAST_MODIFIED
    }

    private void stubHeadRequest(String etag, String lastModified) {
        def headers = new HttpHeaders()
        if (etag != null) {
            headers.setETag(etag)
        }
        if (lastModified != null) {
            headers.set(HttpHeaders.LAST_MODIFIED, lastModified)
        }

        def response = ResponseEntity.ok().headers(headers).build()
        def requestBodyUriSpec = Stub(RestClient.RequestBodyUriSpec)
        def responseSpec = Stub(RestClient.ResponseSpec)

        restClient.method(HttpMethod.HEAD) >> requestBodyUriSpec
        requestBodyUriSpec.uri(_ as Function<UriBuilder, URI>) >> requestBodyUriSpec
        requestBodyUriSpec.retrieve() >> responseSpec
        responseSpec.toBodilessEntity() >> response
    }

    private void stubGetRequest(byte[] body, String etag, String lastModified) {
        def headers = new HttpHeaders()
        if (etag != null) {
            headers.setETag(etag)
        }
        if (lastModified != null) {
            headers.set(HttpHeaders.LAST_MODIFIED, lastModified)
        }

        def response = ResponseEntity.ok().headers(headers).body(body)
        def requestHeadersUriSpec = Stub(RestClient.RequestHeadersUriSpec)
        def responseSpec = Stub(RestClient.ResponseSpec)

        restClient.get() >> requestHeadersUriSpec
        requestHeadersUriSpec.uri(_ as Function<UriBuilder, URI>) >> requestHeadersUriSpec
        requestHeadersUriSpec.retrieve() >> responseSpec
        responseSpec.toEntity(byte[]) >> response
    }

}
