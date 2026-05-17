package korzeniowski.mateusz.dev.external.file;

public record DownloadedFile(
        byte[] bytes,
        String etag,
        String lastModified
) {
}
