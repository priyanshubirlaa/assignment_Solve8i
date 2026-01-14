package com.factory.events.controller;

import com.factory.events.dto.MachineStatsResponse;
import com.factory.events.dto.TopDefectLinesResponse;
import com.factory.events.service.StatsService;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;

@RestController
@RequestMapping("/stats")
public class StatsController {

    private final StatsService statsService;

    public StatsController(StatsService statsService) {
        this.statsService = statsService;
    }

    @GetMapping
    public MachineStatsResponse stats(
            @RequestParam String machineId,
            @RequestParam Instant start,
            @RequestParam Instant end
    ) {
        return statsService.getMachineStats(machineId, start, end);
    }

    @GetMapping("/top-defect-lines")
    public TopDefectLinesResponse topDefectLines(
            @RequestParam String factoryId,
            @RequestParam Instant from,
            @RequestParam Instant to,
            @RequestParam(defaultValue = "10") int limit
    ) {
        return statsService.topDefectLines(factoryId, from, to, limit);
    }
}
