package korzeniowski.mateusz.dev.infrastructure.config;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;

import korzeniowski.mateusz.dev.domain.gtfs.route.Route;
import korzeniowski.mateusz.dev.domain.gtfs.route.RouteId;
import korzeniowski.mateusz.dev.domain.gtfs.stop.Stop;
import korzeniowski.mateusz.dev.domain.gtfs.stop.StopId;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class CacheConfig {
    @Bean
    public Cache<StopId, Stop> stopCache() {
        return Caffeine.newBuilder().build();
    }

    @Bean
    public Cache<StopId, List<RouteId>> stopRouteIdsCache() {
        return Caffeine.newBuilder().build();
    }

    @Bean
    public Cache<RouteId, Route> routeCache() {
        return Caffeine.newBuilder().build();
    }

}
