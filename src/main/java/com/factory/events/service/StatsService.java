package com.factory.events.service;

import com.factory.events.dto.MachineStatsResponse;
import com.factory.events.dto.TopDefectLineResponse;
import com.factory.events.dto.TopDefectLinesResponse;
import com.factory.events.repo.MachineEventRepository;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class StatsService {

    private final MachineEventRepository repo;

    public StatsService(MachineEventRepository repo) {
        this.repo = repo;
    }

    public MachineStatsResponse getMachineStats(String machineId, Instant start, Instant end) {
        long eventsCount = repo.countByMachineIdAndEventTimeGreaterThanEqualAndEventTimeLessThan(machineId, start, end);
        long defectsCount = repo.sumDefectsForMachineWindow(machineId, start, end);

        double windowHours = Duration.between(start, end).toSeconds() / 3600.0;
        double avgDefectRate = windowHours == 0 ? 0.0 : (defectsCount / windowHours);

        String status = avgDefectRate < 2.0 ? "Healthy" : "Warning";

        MachineStatsResponse resp = new MachineStatsResponse();
        resp.setMachineId(machineId);
        resp.setStart(start);
        resp.setEnd(end);
        resp.setEventsCount(eventsCount);
        resp.setDefectsCount(defectsCount);
        resp.setAvgDefectRate(round2(avgDefectRate));
        resp.setStatus(status);

        return resp;
    }

    public TopDefectLinesResponse topDefectLines(String factoryId, Instant from, Instant to, int limit) {
        List<Object[]> rows = repo.aggregateDefectsByLine(factoryId, from, to);

        List<TopDefectLineResponse> list = rows.stream()
                .map(r -> {
                    String lineId = (String) r[0];
                    long eventCount = (long) r[1];
                    long totalDefects = (long) r[2];

                    double defectsPercent = eventCount == 0 ? 0.0 : ((totalDefects * 100.0) / eventCount);
                    return new TopDefectLineResponse(lineId, totalDefects, eventCount, round2(defectsPercent));
                })
                .sorted(Comparator.comparingLong(TopDefectLineResponse::getTotalDefects).reversed())
                .limit(limit)
                .collect(Collectors.toList());

        return new TopDefectLinesResponse(factoryId, list);
    }

    private double round2(double v) {
        return Math.round(v * 100.0) / 100.0;
    }
}
