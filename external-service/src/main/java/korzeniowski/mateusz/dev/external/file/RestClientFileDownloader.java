package korzeniowski.mateusz.dev.external.file;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class RestClientFileDownloader implements FileDownloader {
    private final RestClient restClient;

    @Override
    public Optional<DownloadedFile> downloadIfModified(String path, String etag, String lastModified) {
        var head = restClient.method(HttpMethod.HEAD)
                .uri(builder -> builder.path(path).build())
                .retrieve()
                .toBodilessEntity();

        var headers = head.getHeaders();
        String serverEtag = headers.getETag();
        String serverLastModified = headers.getFirst(HttpHeaders.LAST_MODIFIED);

        if (serverEtag != null && serverEtag.equals(etag)) {
            return Optional.empty();
        }
        if (serverLastModified != null && serverLastModified.equals(lastModified)) {
            return Optional.empty();
        }

        return Optional.of(download(path));
    }

    @Override
    public DownloadedFile download(String path) {
        var response = restClient.get()
                .uri(builder -> builder.path(path).build())
                .retrieve()
                .toEntity(byte[].class);

        var headers = response.getHeaders();
        return new DownloadedFile(
                response.getBody(),
                headers.getETag(),
                headers.getFirst(HttpHeaders.LAST_MODIFIED)
        );
    }

}
