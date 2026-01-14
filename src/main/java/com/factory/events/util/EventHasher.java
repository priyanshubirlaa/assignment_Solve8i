package com.factory.events.util;

import com.factory.events.dto.EventIngestRequest;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

public class EventHasher {

    // We intentionally DO NOT include receivedTime in hash
    public static String hashPayload(EventIngestRequest r) {
        String payload = r.getEventId() + "|" +
                r.getEventTime() + "|" +
                r.getMachineId() + "|" +
                r.getFactoryId() + "|" +
                r.getLineId() + "|" +
                r.getDurationMs() + "|" +
                r.getDefectCount();

        return sha256(payload);
    }

    private static String sha256(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : digest) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) {
            throw new RuntimeException("Hashing failed", e);
        }
    }
}
