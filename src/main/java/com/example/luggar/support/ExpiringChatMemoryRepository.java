package com.example.luggar.support;

import org.springframework.ai.chat.memory.ChatMemoryRepository;
import org.springframework.ai.chat.messages.Message;

import java.time.Clock;
import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ExpiringChatMemoryRepository implements ChatMemoryRepository {

    private record Entry(List<Message> messages, long lastUpdatedMillis) {}

    private final Map<String, Entry> store = new LinkedHashMap<>();
    private final long ttlMillis;
    private final int maxConversations;
    private final Clock clock;

    public ExpiringChatMemoryRepository(Duration ttl, int maxConversations, Clock clock) {
        this.ttlMillis = ttl.toMillis();
        this.maxConversations = maxConversations;
        this.clock = clock;
    }

    @Override
    public synchronized List<String> findConversationIds() {
        evictExpired();
        return new ArrayList<>(store.keySet());
    }

    @Override
    public synchronized List<Message> findByConversationId(String conversationId){
        evictExpired();
        Entry entry = store.get(conversationId);
        return entry == null ? List.of() : entry.messages();
    }

    @Override
    public synchronized void saveAll(String conversationId, List<Message> messages) {
        evictExpired();
        store.remove(conversationId);
        while (store.size() >= maxConversations) {
            var oldest = store.keySet().iterator();
            oldest.next();
            oldest.remove();
        }
        store.put(conversationId, new Entry(List.copyOf(messages), clock.millis()));
    }

    @Override
    public synchronized void deleteByConversationId(String conversationId) {
        store.remove(conversationId);
    }

    private void evictExpired(){
        long now = clock.millis();
        var it = store.values().iterator();
        while (it.hasNext()){
            if (now - it.next().lastUpdatedMillis() > ttlMillis){
                it.remove();
            } else{
                break;
            }
        }
    }

}
