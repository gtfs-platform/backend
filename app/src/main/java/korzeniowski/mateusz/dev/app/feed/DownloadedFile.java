package korzeniowski.mateusz.dev.app.feed;

public record DownloadedFile(
        byte[] bytes,
        String etag,
        String lastModified
) {
}
