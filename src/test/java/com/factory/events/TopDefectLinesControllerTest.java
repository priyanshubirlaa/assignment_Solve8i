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
public class TopDefectLinesControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void topDefectLines_shouldReturnSortedLines() throws Exception {
        String ingest = """
                [
                  {"eventId":"E-30","eventTime":"2026-01-15T01:00:00Z","machineId":"M-1","factoryId":"F01","lineId":"L01","durationMs":1000,"defectCount":5},
                  {"eventId":"E-31","eventTime":"2026-01-15T01:10:00Z","machineId":"M-2","factoryId":"F01","lineId":"L02","durationMs":1000,"defectCount":1}
                ]
                """;

        mockMvc.perform(post("/events/batch").contentType("application/json").content(ingest))
                .andExpect(status().isOk());

        mockMvc.perform(get("/stats/top-defect-lines")
                        .param("factoryId", "F01")
                        .param("from", "2026-01-15T00:00:00Z")
                        .param("to", "2026-01-15T06:00:00Z")
                        .param("limit", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.lines[0].lineId").value("L01"));
    }
}
