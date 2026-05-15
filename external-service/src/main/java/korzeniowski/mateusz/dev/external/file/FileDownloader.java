package korzeniowski.mateusz.dev.external.file;

import java.util.Optional;

public interface FileDownloader {
    Optional<DownloadedFile> downloadIfModified(String path, String etag, String lastModified);

    DownloadedFile download(String path);

}
