package korzeniowski.mateusz.dev.infrastructure.gtfs.repository;

import korzeniowski.mateusz.dev.infrastructure.gtfs.entity.ShapeEntity;
import korzeniowski.mateusz.dev.infrastructure.gtfs.jooq.tables.records.ShapesRecord;
import lombok.RequiredArgsConstructor;
import org.jooq.DSLContext;
import org.jooq.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

import static korzeniowski.mateusz.dev.infrastructure.gtfs.jooq.Tables.SHAPES;

@Repository
@RequiredArgsConstructor
public class ShapeRepository {
    private static final int BATCH_SIZE = 1000;

    private final DSLContext dsl;

    public void saveAll(List<ShapeEntity> shapes) {
        for (int offset = 0; offset < shapes.size(); offset += BATCH_SIZE) {
            var chunk = shapes.subList(offset, Math.min(offset + BATCH_SIZE, shapes.size()));
            dsl.batch(chunk.stream().map(this::upsertQuery).toList()).execute();
        }
    }

    private Query upsertQuery(ShapeEntity shape) {
        var record = toRecord(shape);
        return dsl.insertInto(SHAPES)
                .set(record)
                .onConflict(SHAPES.SHAPE_ID, SHAPES.SHAPE_PT_SEQUENCE)
                .doUpdate()
                .set(record);
    }

    private ShapesRecord toRecord(ShapeEntity shape) {
        var record = new ShapesRecord();
        record.setShapeId(shape.shapeId());
        record.setShapePtLat(shape.shapePtLat());
        record.setShapePtLon(shape.shapePtLon());
        record.setShapePtSequence(shape.shapePtSequence());
        record.setShapeDistTraveled(shape.shapeDistTraveled());
        return record;
    }
}
