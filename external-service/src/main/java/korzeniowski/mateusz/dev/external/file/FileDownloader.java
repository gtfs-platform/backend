package korzeniowski.mateusz.dev.external.file;

import java.util.Optional;

public interface FileDownloader {
    /**
     * HEAD first — returns empty if ETag/Last-Modified unchanged, otherwise fetches and returns the body.
     * Used for static GTFS ZIP (daily feed, conditional download).
     */
    Optional<FileData> downloadIfModified(String url, String etag, String lastModified);

    /**
     * Unconditional GET — always fetches the latest body.
     * Used for GTFS-RT feeds (polled every ~15–30 s).
     */
    FileData download(String url);

}
