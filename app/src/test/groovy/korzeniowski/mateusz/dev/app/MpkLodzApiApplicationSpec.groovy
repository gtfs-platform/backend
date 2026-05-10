package korzeniowski.mateusz.dev.app

import org.springframework.boot.test.context.SpringBootTest
import spock.lang.Specification

@SpringBootTest
class MpkLodzApiApplicationSpec extends Specification {

    def "application context loads"() {
        expect:
        true
    }
}
