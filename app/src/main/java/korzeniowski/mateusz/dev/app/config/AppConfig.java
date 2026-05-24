package korzeniowski.mateusz.dev.app.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

import java.text.Collator;
import java.util.Locale;

@Configuration
@EnableScheduling
@ComponentScan(basePackages = {
        "korzeniowski.mateusz.dev.external",
        "korzeniowski.mateusz.dev.service",
        "korzeniowski.mateusz.dev.infrastructure"
})
public class AppConfig {

    @Bean
    public Collator collator(GtfsProperties gtfsProperties) {
        return Collator.getInstance(Locale.forLanguageTag(gtfsProperties.dataLocale()));
    }

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("MPK API")
                        .description("Public transit API consuming GTFS static and GTFS-RT feeds")
                        .version("1.0.0"));
    }

}
