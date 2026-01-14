package com.factory.events.dto;

import java.util.ArrayList;
import java.util.List;

public class BatchIngestResponse {
    private int accepted;
    private int updated;
    private int deduped;
    private int rejected;
    private List<RejectionItem> rejections = new ArrayList<>();

    public int getAccepted() { return accepted; }
    public void setAccepted(int accepted) { this.accepted = accepted; }

    public int getUpdated() { return updated; }
    public void setUpdated(int updated) { this.updated = updated; }

    public int getDeduped() { return deduped; }
    public void setDeduped(int deduped) { this.deduped = deduped; }

    public int getRejected() { return rejected; }
    public void setRejected(int rejected) { this.rejected = rejected; }

    public List<RejectionItem> getRejections() { return rejections; }
    public void setRejections(List<RejectionItem> rejections) { this.rejections = rejections; }

    public void addRejection(String eventId, String reason) {
        this.rejections.add(new RejectionItem(eventId, reason));
    }
}
