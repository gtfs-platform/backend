package korzeniowski.mateusz.dev.app.stop

import korzeniowski.mateusz.dev.app.stop.domain.StopTestFixtures

class StopResponseTestFixtures {
    static final StopResponse MANUFAKTURA_RESPONSE = StopResponse.from(StopTestFixtures.MANUFAKTURA)

    static final StopResponse PIOTRKOWSKA_CENTRUM_RESPONSE = StopResponse.from(StopTestFixtures.PIOTRKOWSKA_CENTRUM)

    static final StopResponse LODZ_FABRYCZNA_RESPONSE = StopResponse.from(StopTestFixtures.LODZ_FABRYCZNA)

}
