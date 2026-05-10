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
    public Optional<FileData> downloadIfModified(String url, String etag, String lastModified) {
        var head = restClient.method(HttpMethod.HEAD)
                .uri(url)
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

        return Optional.of(fetch(url));
    }

    @Override
    public FileData download(String url) {
        return fetch(url);
    }

    private FileData fetch(String url) {
        var response = restClient.get()
                .uri(url)
                .retrieve()
                .toEntity(byte[].class);

        var headers = response.getHeaders();
        return new FileData(
                response.getBody(),
                headers.getETag(),
                headers.getFirst(HttpHeaders.LAST_MODIFIED)
        );
    }

}
