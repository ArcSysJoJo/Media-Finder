package uga.group2.cs6370.services;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.SessionScope;

import uga.group2.cs6370.models.Media;

/**
 * The current user's chat history. One per login session, like UserService.
 *
 * Logging out doesn't end the session (it only clears the user in UserService), so the history
 * remembers which user it belongs to and starts over if someone else logs in on the same browser.
 */
@Component
@SessionScope
public class ChatSession {
    /** role is "user" or "assistant"; sql is the queries the assistant ran (or null); picks is what it showed in the row. */
    public record Message(String role, String text, String sql, List<Media> picks) {}

    private static final int MAX_MESSAGES = 30;     // kept for showing the conversation again
    private static final int CONTEXT_MESSAGES = 10; // sent to the model so follow-up questions work

    private final List<Message> messages = new ArrayList<>();
    private Integer ownerUserId = null;

    public synchronized List<Message> getMessages(int userId) {
        resetIfOtherUser(userId);
        return List.copyOf(messages);
    }

    /** The last few messages as "User: ..." / "Assistant: ..." lines for the prompt. */
    public synchronized List<String> getContext(int userId) {
        resetIfOtherUser(userId);
        List<String> lines = new ArrayList<>();
        for (Message m : messages.subList(Math.max(0, messages.size() - CONTEXT_MESSAGES), messages.size())) {
            lines.add((m.role().equals("user") ? "User: " : "Assistant: ") + m.text());
        }
        return lines;
    }

    public synchronized void add(int userId, Message message) {
        resetIfOtherUser(userId);
        messages.add(message);
        while (messages.size() > MAX_MESSAGES) {
            messages.remove(0);
        }
    }

    public synchronized void clear() {
        messages.clear();
    }

    private void resetIfOtherUser(int userId) {
        if (ownerUserId == null || ownerUserId != userId) {
            messages.clear();
            ownerUserId = userId;
        }
    }
}
