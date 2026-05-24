package korzeniowski.mateusz.dev.service.gtfs.cache;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CacheWarmer implements ApplicationRunner {
    private final CacheWarmingService cacheWarmingService;

    @Override
    public void run(ApplicationArguments args) {
        cacheWarmingService.warm();
    }

}
