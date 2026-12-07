package uga.group2.cs6370.controllers;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import java.util.List;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import uga.group2.cs6370.dtos.ChatRequest;
import uga.group2.cs6370.dtos.ChatResponse;
import uga.group2.cs6370.services.ChatService;
import uga.group2.cs6370.services.ChatSession;
import uga.group2.cs6370.services.UserService;

@RestController
@RequestMapping("/api/chat")
public class ChatController {
    private final ChatService chatService;
    private final ChatSession chatSession;
    private final UserService userService;

    public ChatController(ChatService chatService, ChatSession chatSession, UserService userService) {
        this.chatService = chatService;
        this.chatSession = chatSession;
        this.userService = userService;
    }

    private int loggedInUserId() {
        return userService.getLoggedInUser().getUserId();
    }

    /** The conversation so far, so the chat panel can show it again after a page change or reload. */
    @GetMapping
    public List<ChatSession.Message> history() {
        return chatSession.getMessages(loggedInUserId());
    }

    @PostMapping
    public ResponseEntity<ChatResponse> chat(@RequestBody ChatRequest request) {
        String message = request.message() == null ? "" : request.message().trim();
        if (message.isEmpty()) {
            return ResponseEntity.badRequest().body(new ChatResponse("Message is empty.", null, List.of()));
        }

        try {
            int userId = loggedInUserId();
            ChatResponse response = chatService.chat(message, userId, chatSession.getContext(userId));
            chatSession.add(userId, new ChatSession.Message("user", message, null, List.of()));
            chatSession.add(userId, new ChatSession.Message("assistant", response.reply(), response.sql(), response.picks()));
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            System.out.println("Chat failed: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(new ChatResponse("The assistant is unavailable right now. Try again later.", null, List.of()));
        }
    }

    @DeleteMapping
    public ResponseEntity<Void> clearHistory() {
        chatSession.clear();
        return ResponseEntity.noContent().build();
    }
}
