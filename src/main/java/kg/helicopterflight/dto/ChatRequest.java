package kg.helicopterflight.dto;

import java.util.ArrayList;
import java.util.List;

public class ChatRequest {

    private List<ChatMessage> messages = new ArrayList<>();

    public List<ChatMessage> getMessages() { return messages; }
    public void setMessages(List<ChatMessage> messages) { this.messages = messages; }
}
