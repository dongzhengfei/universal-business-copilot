package com.dzf.copilot.api;

import com.dzf.copilot.oms.DemoOrder;

import java.util.List;

public record AssistantResponse(
        String traceId,
        String answer,
        List<Citation> citations,
        List<ToolSummary> tools
) {
    public record Citation(String sourceType, String sourceId, String title) { }
    public record ToolSummary(String name, String status, DemoOrder data) { }
}
