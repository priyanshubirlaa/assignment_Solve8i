package com.factory.events.controller;

import com.factory.events.dto.BatchIngestResponse;
import com.factory.events.dto.EventIngestRequest;
import com.factory.events.service.EventIngestService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/events")
public class EventController {

    private final EventIngestService ingestService;

    public EventController(EventIngestService ingestService) {
        this.ingestService = ingestService;
    }

    @PostMapping("/batch")
    public BatchIngestResponse ingestBatch(@RequestBody List<@Valid EventIngestRequest> events) {
        return ingestService.ingestBatch(events);
    }
}
