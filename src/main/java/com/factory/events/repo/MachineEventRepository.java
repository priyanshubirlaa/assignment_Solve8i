package com.factory.events.repo;

import com.factory.events.entity.MachineEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface MachineEventRepository extends JpaRepository<MachineEvent, Long> {

    Optional<MachineEvent> findByEventId(String eventId);

    long countByMachineIdAndEventTimeGreaterThanEqualAndEventTimeLessThan(
            String machineId, Instant start, Instant end
    );

    @Query("""
            SELECT COALESCE(SUM(CASE WHEN e.defectCount = -1 THEN 0 ELSE e.defectCount END),0)
            FROM MachineEvent e
            WHERE e.machineId = :machineId
              AND e.eventTime >= :start
              AND e.eventTime < :end
            """)
    long sumDefectsForMachineWindow(String machineId, Instant start, Instant end);

    @Query("""
            SELECT e.lineId,
                   COUNT(e.id),
                   COALESCE(SUM(CASE WHEN e.defectCount = -1 THEN 0 ELSE e.defectCount END),0)
            FROM MachineEvent e
            WHERE e.factoryId = :factoryId
              AND e.eventTime >= :from
              AND e.eventTime < :to
            GROUP BY e.lineId
            """)
    List<Object[]> aggregateDefectsByLine(String factoryId, Instant from, Instant to);
}
