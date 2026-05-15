CREATE TABLE gtfs_import_state
(
    feed_path     VARCHAR PRIMARY KEY,
    etag          VARCHAR,
    last_modified VARCHAR
);
