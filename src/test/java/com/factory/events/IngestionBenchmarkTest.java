package com.factory.events;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class IngestionBenchmarkTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void ingest1000Events_timing() throws Exception {
        StringBuilder sb = new StringBuilder();
        sb.append("[");

        Instant base = Instant.parse("2026-01-15T00:00:00Z");

        for (int i = 1; i <= 1000; i++) {
            sb.append("""
                    {"eventId":"B-%d","eventTime":"%s","machineId":"M-1","factoryId":"F01","lineId":"L01","durationMs":1000,"defectCount":1}
                    """.formatted(i, base.plusSeconds(i).toString()));

            if (i < 1000) sb.append(",");
        }
        sb.append("]");

        long start = System.nanoTime();

        mockMvc.perform(post("/events/batch")
                        .contentType("application/json")
                        .content(sb.toString()))
                .andExpect(status().isOk());

        long end = System.nanoTime();
        long ms = (end - start) / 1_000_000;

        System.out.println("Benchmark ingest 1000 events took: " + ms + " ms");
    }
}
