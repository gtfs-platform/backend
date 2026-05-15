package korzeniowski.mateusz.dev.external.file;

public record FileData(
        byte[] bytes,
        String etag,
        String lastModified
) {
}
