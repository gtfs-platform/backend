package korzeniowski.mateusz.dev.external.file;

import java.util.Optional;

public interface FileDownloader {
    Optional<FileData> downloadIfModified(String path, String etag, String lastModified);

    FileData download(String path);

}
