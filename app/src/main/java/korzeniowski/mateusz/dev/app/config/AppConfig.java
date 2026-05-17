package korzeniowski.mateusz.dev.app.config;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

@Configuration
@EnableScheduling
@ComponentScan(basePackages = {
        "korzeniowski.mateusz.dev.external",
        "korzeniowski.mateusz.dev.service",
        "korzeniowski.mateusz.dev.infrastructure"
})
public class AppConfig {
}
