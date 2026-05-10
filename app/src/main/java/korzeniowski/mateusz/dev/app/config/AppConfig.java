package korzeniowski.mateusz.dev.app.config;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

@Configuration
@ComponentScan(basePackages = {
        "korzeniowski.mateusz.dev.external",
        "korzeniowski.mateusz.dev.service",
        "korzeniowski.mateusz.dev.infrastructure"
})
public class AppConfig {
}
