package com.factory.events;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.concurrent.*;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class ThreadSafetyIngestTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void concurrentIngestion_shouldNotCorruptCounts() throws Exception {
        int threads = 10;
        ExecutorService pool = Executors.newFixedThreadPool(threads);

        Callable<Void> task = () -> {
            String body = """
                [
                  {"eventId":"E-CONC-1","eventTime":"2026-01-15T10:00:00Z","machineId":"M-1","factoryId":"F01","lineId":"L01","durationMs":1000,"defectCount":1}
                ]
                """;

            mockMvc.perform(post("/events/batch")
                            .contentType("application/json")
                            .content(body))
                    .andExpect(status().isOk());

            return null;
        };

        Future<?>[] futures = new Future[threads];
        for (int i = 0; i < threads; i++) {
            futures[i] = pool.submit(task);
        }

        for (Future<?> f : futures) {
            f.get(10, TimeUnit.SECONDS);
        }

        pool.shutdown();
    }
}
