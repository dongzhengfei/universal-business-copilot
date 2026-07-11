package com.dzf.copilot.api;

import jakarta.validation.constraints.NotBlank;

public record CreateConversationRequest(
        @NotBlank String tenantId,
        @NotBlank String userId
) { }
