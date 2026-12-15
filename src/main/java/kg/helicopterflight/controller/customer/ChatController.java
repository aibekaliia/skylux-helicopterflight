package kg.helicopterflight.controller.customer;

import kg.helicopterflight.dto.ChatRequest;
import kg.helicopterflight.service.ChatService;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/** The chat widget sends the conversation here and shows the answer. */
@RestController
public class ChatController {

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @PostMapping("/api/chat")
    public Map<String, String> chat(@RequestBody ChatRequest request) {
        String answer = chatService.ask(request.getMessages(), LocaleContextHolder.getLocale());
        return Map.of("answer", answer);
    }
}
