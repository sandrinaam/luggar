package com.example.luggar.support;

import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;

import java.time.Duration;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ExpiringChatMemoryRepositoryTest {

    private final RateLimiterTest.MutableClock clock = new RateLimiterTest.MutableClock();

    private ExpiringChatMemoryRepository repo(int maxConversations) {
        return new ExpiringChatMemoryRepository(Duration.ofMinutes(30), maxConversations, clock);
    }

    private static List<Message> msgs(String text) {
        return List.of(new UserMessage(text));
    }

    @Test
    void storesAndReturnsMessages() {
        var repo = repo(10);
        repo.saveAll("a", msgs("hi"));

        assertThat(repo.findByConversationId("a")).hasSize(1);
        assertThat(repo.findConversationIds()).containsExactly("a");
    }

    @Test
    void unknownConversationIsEmpty() {
        assertThat(repo(10).findByConversationId("nope")).isEmpty();
    }

    @Test
    void forgetsConversationsAfterTheTtl() {
        var repo = repo(10);
        repo.saveAll("a", msgs("hi"));

        clock.advanceSeconds(31 * 60);

        assertThat(repo.findByConversationId("a")).isEmpty();
        assertThat(repo.findConversationIds()).isEmpty();
    }

    @Test
    void savingRefreshesTheExpiry() {
        var repo = repo(10);
        repo.saveAll("a", msgs("hi"));
        clock.advanceSeconds(20 * 60);
        repo.saveAll("a", msgs("hi again"));
        clock.advanceSeconds(20 * 60);   // 40 min since first save, 20 since the last

        assertThat(repo.findByConversationId("a")).hasSize(1);
    }

    @Test
    void evictsTheLeastRecentlyUpdatedWhenFull() {
        var repo = repo(2);
        repo.saveAll("a", msgs("1"));
        repo.saveAll("b", msgs("2"));
        repo.saveAll("c", msgs("3"));

        assertThat(repo.findConversationIds()).containsExactlyInAnyOrder("b", "c");
    }

    @Test
    void updatingAnExistingConversationDoesNotEvictOthers() {
        var repo = repo(2);
        repo.saveAll("a", msgs("1"));
        repo.saveAll("b", msgs("2"));
        repo.saveAll("a", msgs("3"));    // a is updated, not new

        assertThat(repo.findConversationIds()).containsExactlyInAnyOrder("a", "b");

        repo.saveAll("c", msgs("4"));    // now b is the oldest
        assertThat(repo.findConversationIds()).containsExactlyInAnyOrder("a", "c");
    }

    @Test
    void deleteRemovesTheConversation() {
        var repo = repo(10);
        repo.saveAll("a", msgs("hi"));
        repo.deleteByConversationId("a");

        assertThat(repo.findConversationIds()).isEmpty();
    }
}