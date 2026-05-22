package korzeniowski.mateusz.dev.app

import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.context.ApplicationContext
import org.springframework.context.annotation.Import
import org.springframework.test.context.ActiveProfiles
import spock.lang.Specification

@SpringBootTest
@ActiveProfiles("test")
@Import(TestContainersConfig)
@SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
class ApplicationContextSpec extends Specification {

    @Autowired
    ApplicationContext applicationContext

    def "should load application context successfully"() {
        expect:
        applicationContext != null
    }
}
