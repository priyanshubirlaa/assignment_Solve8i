package com.factory.events.dto;

import java.util.List;

public class TopDefectLinesResponse {
    private String factoryId;
    private List<TopDefectLineResponse> lines;

    public TopDefectLinesResponse() {}

    public TopDefectLinesResponse(String factoryId, List<TopDefectLineResponse> lines) {
        this.factoryId = factoryId;
        this.lines = lines;
    }

    public String getFactoryId() { return factoryId; }
    public void setFactoryId(String factoryId) { this.factoryId = factoryId; }

    public List<TopDefectLineResponse> getLines() { return lines; }
    public void setLines(List<TopDefectLineResponse> lines) { this.lines = lines; }
}
