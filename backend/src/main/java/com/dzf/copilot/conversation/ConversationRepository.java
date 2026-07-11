package com.dzf.copilot.conversation;

import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class ConversationRepository {
    private final ConcurrentHashMap<String, Conversation> conversations = new ConcurrentHashMap<>();

    public Conversation create(String tenantId, String userId) {
        Conversation conversation = new Conversation(UUID.randomUUID().toString(), tenantId, userId);
        conversations.put(conversation.id(), conversation);
        return conversation;
    }

    public Optional<Conversation> findById(String id) {
        return Optional.ofNullable(conversations.get(id));
    }
}
