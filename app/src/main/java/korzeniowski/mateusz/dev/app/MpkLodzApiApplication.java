package korzeniowski.mateusz.dev.app;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = "korzeniowski.mateusz.dev")
public class MpkLodzApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(MpkLodzApiApplication.class, args);
    }
}
