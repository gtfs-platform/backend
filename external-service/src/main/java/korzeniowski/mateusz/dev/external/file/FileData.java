package korzeniowski.mateusz.dev.external.file;

public record FileData(
        byte[] content,
        String etag,
        String lastModified
) {
}
