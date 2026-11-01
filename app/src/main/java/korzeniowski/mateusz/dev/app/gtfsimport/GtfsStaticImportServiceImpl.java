package korzeniowski.mateusz.dev.app.gtfsimport;

import korzeniowski.mateusz.dev.app.feed.FileDownloader;
import korzeniowski.mateusz.dev.app.feed.RestClientProperties;
import korzeniowski.mateusz.dev.app.gtfsimport.loader.GtfsBulkLoader;
import korzeniowski.mateusz.dev.app.gtfsimport.parser.GtfsStaticParser;
import korzeniowski.mateusz.dev.app.gtfsimport.state.GtfsImportState;
import korzeniowski.mateusz.dev.app.gtfsimport.state.GtfsImportStateRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StopWatch;

import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class GtfsStaticImportServiceImpl implements GtfsStaticImportService {
    private final FileDownloader fileDownloader;
    private final RestClientProperties properties;
    private final GtfsStaticParser parser;
    private final GtfsBulkLoader gtfsBulkLoader;
    private final GtfsImportStateRepository importStateRepository;

    @Override
    @Transactional
    public boolean importStaticFeed() {
        var path = properties.feeds().staticPath();
        var stopWatch = new StopWatch("GTFS static import");

        stopWatch.start("download");
        var state = importStateRepository.findByFeedPath(path);
        var fileData = fileDownloader.downloadIfModified(
                path,
                state.map(GtfsImportState::etag).orElse(null),
                state.map(GtfsImportState::lastModified).orElse(null)
        );
        stopWatch.stop();

        if (fileData.isEmpty()) {
            log.info("GTFS feed unchanged (ETag/Last-Modified match), skipping import");
            return false;
        }

        var downloaded = fileData.get();
        importStateRepository.upsert(path, downloaded.etag(), downloaded.lastModified());

        stopWatch.start("parse");
        var data = parser.parse(downloaded.bytes());
        stopWatch.stop();

        stopWatch.start("save");
        gtfsBulkLoader.replace(data);
        stopWatch.stop();

        log.debug(stopWatch.prettyPrint(TimeUnit.SECONDS));

        return true;
    }

}
