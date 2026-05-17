package korzeniowski.mateusz.dev.external.file

class DownloadedFileTestFixtures {

    static final String ETAG = '"abc123"'
    static final String LAST_MODIFIED = "Wed, 01 Jan 2025 00:00:00 GMT"
    static final byte[] BODY = "file-content".bytes

    static DownloadedFile valid() {
        new DownloadedFile(BODY, ETAG, LAST_MODIFIED)
    }

    static DownloadedFile withoutCachingHeaders() {
        new DownloadedFile(BODY, null, null)
    }

}
