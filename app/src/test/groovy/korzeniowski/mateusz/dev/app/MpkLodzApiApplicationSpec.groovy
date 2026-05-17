package korzeniowski.mateusz.dev.app

import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest
import spock.lang.Specification

@WebMvcTest
class MpkLodzApiApplicationSpec extends Specification {

    def "web context loads"() {
        expect:
        true
    }
}
