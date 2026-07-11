package com.dzf.copilot.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SendMessageRequest(
        @NotBlank @Size(max = 2_000) String content,
        PageContext pageContext
) {
    public record PageContext(String entityType, String entityId) { }
}
