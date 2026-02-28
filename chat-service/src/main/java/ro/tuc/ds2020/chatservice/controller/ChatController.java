package ro.tuc.ds2020.chatservice.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ro.tuc.ds2020.chatservice.dto.ChatMessageDTO;
import ro.tuc.ds2020.chatservice.service.ChatService;

import java.util.List;

@RestController
@RequestMapping("/chat")
@CrossOrigin
public class ChatController {

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @GetMapping("/history/{userId}")
    public ResponseEntity<List<ChatMessageDTO>> getChatHistory(@PathVariable String userId) {
        return ResponseEntity.ok(chatService.getChatHistory(userId));
    }

    @GetMapping("/admin/conversations")
    public ResponseEntity<List<String>> getAdminConversations() {
        return ResponseEntity.ok(chatService.getAdminConversations());
    }
}
