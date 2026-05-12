CREATE TABLE agency
(
    agency_id       VARCHAR PRIMARY KEY,
    agency_name     VARCHAR NOT NULL,
    agency_url      VARCHAR NOT NULL,
    agency_timezone VARCHAR NOT NULL,
    agency_lang     VARCHAR,
    agency_phone    VARCHAR,
    agency_fare_url VARCHAR,
    agency_email    VARCHAR
);

CREATE TABLE routes
(
    route_id            VARCHAR PRIMARY KEY,
    agency_id           VARCHAR,
    route_short_name    VARCHAR,
    route_long_name     VARCHAR,
    route_desc          TEXT,
    route_type          SMALLINT NOT NULL,
    route_url           VARCHAR,
    route_color         VARCHAR,
    route_text_color    VARCHAR,
    route_sort_order    INTEGER,
    continuous_pickup   SMALLINT,
    continuous_drop_off SMALLINT
);

CREATE TABLE calendar
(
    service_id VARCHAR PRIMARY KEY,
    monday     BOOLEAN NOT NULL,
    tuesday    BOOLEAN NOT NULL,
    wednesday  BOOLEAN NOT NULL,
    thursday   BOOLEAN NOT NULL,
    friday     BOOLEAN NOT NULL,
    saturday   BOOLEAN NOT NULL,
    sunday     BOOLEAN NOT NULL,
    start_date DATE    NOT NULL,
    end_date   DATE    NOT NULL
);

CREATE TABLE calendar_dates
(
    service_id     VARCHAR  NOT NULL,
    date           DATE     NOT NULL,
    exception_type SMALLINT NOT NULL,
    PRIMARY KEY (service_id, date)
);

CREATE TABLE trips
(
    trip_id               VARCHAR PRIMARY KEY,
    route_id              VARCHAR NOT NULL,
    service_id            VARCHAR NOT NULL,
    trip_headsign         VARCHAR,
    trip_short_name       VARCHAR,
    direction_id          SMALLINT,
    block_id              VARCHAR,
    shape_id              VARCHAR,
    wheelchair_accessible SMALLINT,
    bikes_allowed         SMALLINT
);

CREATE TABLE stops
(
    stop_id             VARCHAR PRIMARY KEY,
    stop_code           VARCHAR,
    stop_name           VARCHAR,
    stop_desc           TEXT,
    stop_lat            DOUBLE PRECISION,
    stop_lon            DOUBLE PRECISION,
    zone_id             VARCHAR,
    stop_url            VARCHAR,
    location_type       SMALLINT,
    parent_station      VARCHAR,
    stop_timezone       VARCHAR,
    wheelchair_boarding SMALLINT
);

CREATE TABLE stop_times
(
    trip_id             VARCHAR NOT NULL,
    arrival_time INTERVAL NOT NULL,
    departure_time INTERVAL NOT NULL,
    stop_id             VARCHAR NOT NULL,
    stop_sequence       INTEGER NOT NULL,
    stop_headsign       VARCHAR,
    pickup_type         SMALLINT,
    drop_off_type       SMALLINT,
    shape_dist_traveled DOUBLE PRECISION,
    timepoint           SMALLINT,
    PRIMARY KEY (trip_id, stop_sequence)
);

CREATE TABLE shapes
(
    shape_id            VARCHAR          NOT NULL,
    shape_pt_lat        DOUBLE PRECISION NOT NULL,
    shape_pt_lon        DOUBLE PRECISION NOT NULL,
    shape_pt_sequence   INTEGER          NOT NULL,
    shape_dist_traveled DOUBLE PRECISION,
    PRIMARY KEY (shape_id, shape_pt_sequence)
);

CREATE TABLE feed_info
(
    feed_publisher_name VARCHAR PRIMARY KEY,
    feed_publisher_url  VARCHAR NOT NULL,
    feed_lang           VARCHAR NOT NULL,
    feed_start_date     DATE,
    feed_end_date       DATE,
    feed_version        VARCHAR,
    feed_contact_email  VARCHAR,
    feed_contact_url    VARCHAR
);
