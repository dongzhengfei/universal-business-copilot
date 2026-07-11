package com.dzf.copilot.api;

import com.dzf.copilot.audit.AuditService;
import com.dzf.copilot.conversation.Conversation;
import com.dzf.copilot.conversation.ConversationRepository;
import com.dzf.copilot.conversation.CopilotService;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

import java.util.List;

@RestController
@RequestMapping("/api/v1/conversations")
public class ConversationController {
    private final ConversationRepository conversationRepository;
    private final CopilotService copilotService;
    private final AuditService auditService;

    public ConversationController(ConversationRepository conversationRepository, CopilotService copilotService, AuditService auditService) {
        this.conversationRepository = conversationRepository;
        this.copilotService = copilotService;
        this.auditService = auditService;
    }

    @PostMapping
    public Conversation create(@Valid @RequestBody CreateConversationRequest request) {
        return conversationRepository.create(request.tenantId(), request.userId());
    }

    @PostMapping("/{conversationId}/messages")
    public AssistantResponse sendMessage(@PathVariable String conversationId, @Valid @RequestBody SendMessageRequest request) {
        return copilotService.reply(conversationId, request);
    }

    @PostMapping(value = "/{conversationId}/messages/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<ServerSentEvent<AssistantResponse>> sendMessageStream(@PathVariable String conversationId,
                                                                        @Valid @RequestBody SendMessageRequest request) {
        AssistantResponse response = copilotService.reply(conversationId, request);
        return Flux.just(ServerSentEvent.builder(response).event("message.completed").build());
    }

    @GetMapping("/{conversationId}")
    public Conversation getConversation(@PathVariable String conversationId) {
        return conversationRepository.findById(conversationId)
                .orElseThrow(() -> new IllegalArgumentException("会话不存在"));
    }

    @GetMapping("/audit/{traceId}")
    public List<AuditService.AuditEvent> getAudit(@PathVariable String traceId) {
        return auditService.findByTraceId(traceId);
    }
}
