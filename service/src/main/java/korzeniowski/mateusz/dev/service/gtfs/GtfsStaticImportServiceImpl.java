package korzeniowski.mateusz.dev.service.gtfs;

import korzeniowski.mateusz.dev.external.file.FileDownloader;
import korzeniowski.mateusz.dev.external.web.config.RestClientProperties;
import korzeniowski.mateusz.dev.service.gtfs.parser.GtfsStaticParser;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StopWatch;

import java.util.Objects;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class GtfsStaticImportServiceImpl implements GtfsStaticImportService {
    private final FileDownloader fileDownloader;
    private final RestClientProperties properties;
    private final GtfsStaticParser parser;
    private final GtfsBulkLoader gtfsBulkLoader;

    @Override
    @Transactional
    public void importStaticFeed() {
        var stopWatch = new StopWatch("GTFS static import");

        stopWatch.start("download");
        var fileData = fileDownloader.download(properties.feeds().staticPath());
        stopWatch.stop();

        stopWatch.start("parse");
        var data = parser.parse(fileData.bytes());
        stopWatch.stop();

        if (!data.feedInfos().isEmpty()) {
            var newVersion = data.feedInfos().getFirst().feedVersion();
            if (newVersion != null && Objects.equals(newVersion, gtfsBulkLoader.currentFeedVersion())) {
                log.info("GTFS feed unchanged (version {}), skipping import", newVersion);
                return;
            }
        }

        stopWatch.start("save");
        gtfsBulkLoader.replace(data);
        stopWatch.stop();

        log.debug(stopWatch.prettyPrint(TimeUnit.SECONDS));
    }

}
