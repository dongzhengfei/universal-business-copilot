package com.dzf.copilot.conversation;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public class Conversation {
    private final String id;
    private final String tenantId;
    private final String userId;
    private final Instant createdAt;
    private final List<Message> messages = new ArrayList<>();

    public Conversation(String id, String tenantId, String userId) {
        this.id = id;
        this.tenantId = tenantId;
        this.userId = userId;
        this.createdAt = Instant.now();
    }

    public void addMessage(String role, String content) {
        messages.add(new Message(role, content, Instant.now()));
    }

    public String id() { return id; }
    public String tenantId() { return tenantId; }
    public String userId() { return userId; }
    public Instant createdAt() { return createdAt; }
    public List<Message> messages() { return List.copyOf(messages); }

    // JSON API uses JavaBean accessors; the concise accessors above remain for domain code.
    public String getId() { return id; }
    public String getTenantId() { return tenantId; }
    public String getUserId() { return userId; }
    public Instant getCreatedAt() { return createdAt; }
    public List<Message> getMessages() { return List.copyOf(messages); }

    public record Message(String role, String content, Instant createdAt) { }
}
