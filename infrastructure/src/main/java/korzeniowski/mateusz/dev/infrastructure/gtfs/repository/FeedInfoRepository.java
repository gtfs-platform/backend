package korzeniowski.mateusz.dev.infrastructure.gtfs.repository;

import korzeniowski.mateusz.dev.infrastructure.gtfs.entity.FeedInfoEntity;
import korzeniowski.mateusz.dev.infrastructure.gtfs.jooq.tables.records.FeedInfoRecord;
import lombok.RequiredArgsConstructor;
import org.jooq.DSLContext;
import org.jooq.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

import static korzeniowski.mateusz.dev.infrastructure.gtfs.jooq.Tables.FEED_INFO;

@Repository
@RequiredArgsConstructor
public class FeedInfoRepository {
    private static final int BATCH_SIZE = 50;

    private final DSLContext dsl;

    public void saveAll(List<FeedInfoEntity> feedInfos) {
        for (int offset = 0; offset < feedInfos.size(); offset += BATCH_SIZE) {
            var chunk = feedInfos.subList(offset, Math.min(offset + BATCH_SIZE, feedInfos.size()));
            dsl.batch(chunk.stream().map(this::upsertQuery).toList()).execute();
        }
    }

    private Query upsertQuery(FeedInfoEntity feedInfo) {
        var record = toRecord(feedInfo);
        return dsl.insertInto(FEED_INFO)
                .set(record)
                .onConflict(FEED_INFO.FEED_PUBLISHER_NAME)
                .doUpdate()
                .set(record);
    }

    private FeedInfoRecord toRecord(FeedInfoEntity feedInfo) {
        var record = new FeedInfoRecord();
        record.setFeedPublisherName(feedInfo.feedPublisherName());
        record.setFeedPublisherUrl(feedInfo.feedPublisherUrl());
        record.setFeedLang(feedInfo.feedLang());
        record.setFeedStartDate(feedInfo.feedStartDate());
        record.setFeedEndDate(feedInfo.feedEndDate());
        record.setFeedVersion(feedInfo.feedVersion());
        record.setFeedContactEmail(feedInfo.feedContactEmail());
        record.setFeedContactUrl(feedInfo.feedContactUrl());
        return record;
    }
}
