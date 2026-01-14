package com.factory.events;

import com.factory.events.entity.MachineEvent;
import com.factory.events.repo.MachineEventRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class EventIngestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private MachineEventRepository machineEventRepository;

    // ✅ Mandatory Test 1
    @Test
    void identicalDuplicateEventId_shouldBeDeduped() throws Exception {
        String body = """
                [
                  {"eventId":"E-1","eventTime":"2026-01-15T10:00:00Z","machineId":"M-1","factoryId":"F01","lineId":"L01","durationMs":1000,"defectCount":1},
                  {"eventId":"E-1","eventTime":"2026-01-15T10:00:00Z","machineId":"M-1","factoryId":"F01","lineId":"L01","durationMs":1000,"defectCount":1}
                ]
                """;

        mockMvc.perform(post("/events/batch")
                        .contentType("application/json")
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accepted").value(1))
                .andExpect(jsonPath("$.deduped").value(1));
    }

    // ✅ Mandatory Test 4
    @Test
    void invalidDurationRejected() throws Exception {
        String body = """
                [
                  {"eventId":"E-2","eventTime":"2026-01-15T10:00:00Z","machineId":"M-1","factoryId":"F01","lineId":"L01","durationMs":999999999,"defectCount":0}
                ]
                """;

        mockMvc.perform(post("/events/batch")
                        .contentType("application/json")
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rejected").value(1))
                .andExpect(jsonPath("$.rejections[0].reason").value("INVALID_DURATION"));
    }

    // ✅ Mandatory Test 2
    @Test
    void differentPayload_newerReceivedTime_shouldUpdate() throws Exception {

        // 1) First ingest
        String body1 = """
                [
                  {"eventId":"E-UPD-1","eventTime":"2026-01-15T10:00:00Z","machineId":"M-10","factoryId":"F01","lineId":"L01","durationMs":1000,"defectCount":1}
                ]
                """;

        mockMvc.perform(post("/events/batch")
                        .contentType("application/json")
                        .content(body1))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accepted").value(1));

        // 2) Second ingest with SAME eventId but DIFFERENT payload
        // newer request => newer backend receivedTime => update happens
        String body2 = """
                [
                  {"eventId":"E-UPD-1","eventTime":"2026-01-15T10:05:00Z","machineId":"M-10","factoryId":"F01","lineId":"L01","durationMs":2000,"defectCount":3}
                ]
                """;

        mockMvc.perform(post("/events/batch")
                        .contentType("application/json")
                        .content(body2))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.updated").value(1));
    }

    // ✅ Mandatory Test 3
    @Test
    void differentPayload_olderReceivedTime_shouldBeIgnored() throws Exception {

        // Insert initial event directly in DB with VERY NEW receivedTime (far future)
        MachineEvent existing = new MachineEvent();
        existing.setEventId("E-UPD-OLD-1");
        existing.setEventTime(Instant.parse("2026-01-15T10:00:00Z"));
        existing.setReceivedTime(Instant.parse("2099-01-01T00:00:00Z")); // very new (future)
        existing.setMachineId("M-10");
        existing.setFactoryId("F01");
        existing.setLineId("L01");
        existing.setDurationMs(1000);
        existing.setDefectCount(1);
        existing.setPayloadHash("old_hash"); // any placeholder

        machineEventRepository.save(existing);

        // Now send same eventId but different payload
        // This request arrives now, so backend receivedTime will be older than 2099 -> must be ignored
        String body = """
                [
                  {"eventId":"E-UPD-OLD-1","eventTime":"2026-01-15T10:05:00Z","machineId":"M-10","factoryId":"F01","lineId":"L01","durationMs":2000,"defectCount":5}
                ]
                """;

        mockMvc.perform(post("/events/batch")
                        .contentType("application/json")
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.updated").value(0))
                // In this implementation, ignored update is counted as "deduped"
                .andExpect(jsonPath("$.deduped").value(1));

        // Verify DB record NOT overwritten
        MachineEvent after = machineEventRepository.findByEventId("E-UPD-OLD-1").orElseThrow();

        Assertions.assertEquals(1000, after.getDurationMs());
        Assertions.assertEquals(1, after.getDefectCount());
        Assertions.assertEquals(Instant.parse("2099-01-01T00:00:00Z"), after.getReceivedTime());
    }

    // ✅ Mandatory Test 5
    @Test
    void futureEventTimeRejected() throws Exception {

        // Far future time -> definitely > 15 minutes in future
        String body = """
                [
                  {"eventId":"E-FUT-1","eventTime":"2099-01-01T10:00:00Z","machineId":"M-1","factoryId":"F01","lineId":"L01","durationMs":1000,"defectCount":0}
                ]
                """;

        mockMvc.perform(post("/events/batch")
                        .contentType("application/json")
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rejected").value(1))
                .andExpect(jsonPath("$.rejections[0].reason").value("FUTURE_EVENT_TIME"));
    }
}
