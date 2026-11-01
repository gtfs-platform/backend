package korzeniowski.mateusz.dev.app.feed

class DownloadedFileTestFixtures {
    static final String ETAG = '"abc123"'
    static final String LAST_MODIFIED = "Wed, 01 Jan 2025 00:00:00 GMT"
    static final byte[] BODY = "file-content".bytes

    static final DownloadedFile DOWNLOADED_FILE_WITH_CACHING_HEADERS = new DownloadedFile(BODY, ETAG, LAST_MODIFIED)

    static final DownloadedFile DOWNLOADED_FILE_WITHOUT_CACHING_HEADERS = new DownloadedFile(BODY, null, null)

}
