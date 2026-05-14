package korzeniowski.mateusz.dev.service.gtfs;

import korzeniowski.mateusz.dev.external.web.config.RestClientProperties;
import korzeniowski.mateusz.dev.external.file.FileDownloader;
import korzeniowski.mateusz.dev.infrastructure.gtfs.repository.AgencyRepository;
import korzeniowski.mateusz.dev.infrastructure.gtfs.repository.CalendarDateRepository;
import korzeniowski.mateusz.dev.infrastructure.gtfs.repository.CalendarRepository;
import korzeniowski.mateusz.dev.infrastructure.gtfs.repository.FeedInfoRepository;
import korzeniowski.mateusz.dev.infrastructure.gtfs.repository.RouteRepository;
import korzeniowski.mateusz.dev.infrastructure.gtfs.repository.ShapeRepository;
import korzeniowski.mateusz.dev.infrastructure.gtfs.repository.StopRepository;
import korzeniowski.mateusz.dev.infrastructure.gtfs.repository.StopTimeRepository;
import korzeniowski.mateusz.dev.infrastructure.gtfs.repository.TripRepository;
import korzeniowski.mateusz.dev.service.gtfs.parser.GtfsStaticParser;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class GtfsStaticImportServiceImpl implements GtfsStaticImportService {
    private final FileDownloader fileDownloader;
    private final RestClientProperties properties;
    private final GtfsStaticParser parser;
    private final AgencyRepository agencyRepository;
    private final CalendarRepository calendarRepository;
    private final CalendarDateRepository calendarDateRepository;
    private final RouteRepository routeRepository;
    private final StopRepository stopRepository;
    private final ShapeRepository shapeRepository;
    private final TripRepository tripRepository;
    private final StopTimeRepository stopTimeRepository;
    private final FeedInfoRepository feedInfoRepository;

    @Override
    public void importStaticFeed() {
        var fileData = fileDownloader.download(properties.feeds().staticPath());
        var data = parser.parse(fileData.bytes());

        agencyRepository.saveAll(data.agencies());
        calendarRepository.saveAll(data.calendars());
        calendarDateRepository.saveAll(data.calendarDates());
        routeRepository.saveAll(data.routes());
        stopRepository.saveAll(data.stops());
        shapeRepository.saveAll(data.shapes());
        tripRepository.saveAll(data.trips());
        stopTimeRepository.saveAll(data.stopTimes());
        feedInfoRepository.saveAll(data.feedInfos());
    }
}
