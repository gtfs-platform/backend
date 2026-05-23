package korzeniowski.mateusz.dev.service.gtfs.stop

class StopFilterTestFixtures {
    static final StopFilter EMPTY = new StopFilter(null)

    static final StopFilter BY_NAME_MATCHING = new StopFilter("Manufaktura")

    static final StopFilter BY_NAME_NOT_MATCHING = new StopFilter("Niepodległości")

}
