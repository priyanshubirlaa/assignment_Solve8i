package com.factory.events;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class StatsControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void defectCountMinusOne_shouldBeIgnoredInDefectTotals() throws Exception {
        String ingest = """
                [
                  {"eventId":"E-10","eventTime":"2026-01-15T01:00:00Z","machineId":"M-99","factoryId":"F01","lineId":"L01","durationMs":1000,"defectCount":-1},
                  {"eventId":"E-11","eventTime":"2026-01-15T01:10:00Z","machineId":"M-99","factoryId":"F01","lineId":"L01","durationMs":1000,"defectCount":2}
                ]
                """;

        mockMvc.perform(post("/events/batch").contentType("application/json").content(ingest))
                .andExpect(status().isOk());

        mockMvc.perform(get("/stats")
                        .param("machineId", "M-99")
                        .param("start", "2026-01-15T00:00:00Z")
                        .param("end", "2026-01-15T06:00:00Z"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.eventsCount").value(2))
                .andExpect(jsonPath("$.defectsCount").value(2));
    }

    @Test
    void startInclusive_endExclusive_boundaryCorrectness() throws Exception {
        String ingest = """
                [
                  {"eventId":"E-20","eventTime":"2026-01-15T00:00:00Z","machineId":"M-1","factoryId":"F01","lineId":"L01","durationMs":1000,"defectCount":1},
                  {"eventId":"E-21","eventTime":"2026-01-15T06:00:00Z","machineId":"M-1","factoryId":"F01","lineId":"L01","durationMs":1000,"defectCount":1}
                ]
                """;

        mockMvc.perform(post("/events/batch").contentType("application/json").content(ingest))
                .andExpect(status().isOk());

        mockMvc.perform(get("/stats")
                        .param("machineId", "M-1")
                        .param("start", "2026-01-15T00:00:00Z")
                        .param("end", "2026-01-15T06:00:00Z"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.eventsCount").value(1));
    }
}
