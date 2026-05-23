package korzeniowski.mateusz.dev.app.config;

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

}
