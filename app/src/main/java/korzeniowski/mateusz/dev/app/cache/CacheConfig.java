package korzeniowski.mateusz.dev.app.cache;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import korzeniowski.mateusz.dev.app.departure.DepartureCacheKey;
import korzeniowski.mateusz.dev.app.departure.domain.Departure;
import korzeniowski.mateusz.dev.app.realtime.domain.TripDelay;
import korzeniowski.mateusz.dev.app.realtime.domain.TripId;
import korzeniowski.mateusz.dev.app.route.domain.Route;
import korzeniowski.mateusz.dev.app.route.domain.RouteId;
import korzeniowski.mateusz.dev.app.stop.domain.Stop;
import korzeniowski.mateusz.dev.app.stop.domain.StopId;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;

@Configuration
public class CacheConfig {
    private static final long ACTIVE_SERVICES_CACHE_EXPIRY_IN_SECONDS = 60 * 60 * 6;
    private static final long DEPARTURES_CACHE_EXPIRY_IN_SECONDS = 60 * 5;
    private static final long TRIP_DELAYS_CACHE_EXPIRY_IN_SECONDS = 30;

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

    @Bean
    public Cache<LocalDate, Set<String>> activeServicesCache() {
        return Caffeine.newBuilder()
                .expireAfterWrite(ACTIVE_SERVICES_CACHE_EXPIRY_IN_SECONDS, TimeUnit.SECONDS)
                .build();
    }

    @Bean
    public Cache<DepartureCacheKey, List<Departure>> departuresCache() {
        return Caffeine.newBuilder()
                .expireAfterWrite(DEPARTURES_CACHE_EXPIRY_IN_SECONDS, TimeUnit.SECONDS)
                .build();
    }

    @Bean
    public Cache<TripId, List<TripDelay>> tripDelaysCache() {
        return Caffeine.newBuilder()
                .expireAfterWrite(TRIP_DELAYS_CACHE_EXPIRY_IN_SECONDS, TimeUnit.SECONDS)
                .build();
    }

}
