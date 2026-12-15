package kg.helicopterflight.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import kg.helicopterflight.dto.ChatMessage;
import kg.helicopterflight.model.FaqItem;
import kg.helicopterflight.model.Helicopter;
import kg.helicopterflight.model.Tour;
import kg.helicopterflight.model.TourDeparture;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * The AI assistant of the site. It sends the question to the AI API together with the real data of the site
 * (tours, helicopters, FAQ, contacts), so the answers are based on our information.
 * If there is no API key (or the API fails) a simple keyword search in the FAQ and tours is used.
 */
@Service
public class ChatService {

    private static final Logger log = LoggerFactory.getLogger(ChatService.class);
    private static final String API_URL = "https://api.anthropic.com/v1/messages";

    private final String apiKey;
    private final String model;
    private final ObjectMapper mapper;
    private final MessageSource messageSource;
    private final TourService tourService;
    private final HelicopterService helicopterService;
    private final FaqService faqService;
    private final SettingsService settingsService;
    private final HttpClient httpClient = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();

    public ChatService(@Value("${ai.api-key:}") String apiKey,
                       @Value("${ai.model:claude-sonnet-5-5}") String model,
                       ObjectMapper mapper,
                       MessageSource messageSource,
                       TourService tourService,
                       HelicopterService helicopterService,
                       FaqService faqService,
                       SettingsService settingsService) {
        this.apiKey = apiKey;
        this.model = model;
        this.mapper = mapper;
        this.messageSource = messageSource;
        this.tourService = tourService;
        this.helicopterService = helicopterService;
        this.faqService = faqService;
        this.settingsService = settingsService;
    }

    public String ask(List<ChatMessage> history, Locale locale) {
        List<ChatMessage> messages = cleanHistory(history);
        if (messages.isEmpty()) {
            return messageSource.getMessage("chat.fallback", null, locale);
        }
        String question = messages.get(messages.size() - 1).getContent();
        if (apiKey != null && !apiKey.isBlank()) {
            try {
                return askAi(messages);
            } catch (Exception ex) {
                log.warn("AI request failed, using the simple answer: {}", ex.getMessage());
            }
        }
        return simpleAnswer(question, locale);
    }

    /** Keeps the last 8 messages, only user/assistant, and the conversation must start and end with the user. */
    private List<ChatMessage> cleanHistory(List<ChatMessage> history) {
        List<ChatMessage> result = new ArrayList<>();
        if (history == null) {
            return result;
        }
        for (ChatMessage m : history) {
            if (m == null || m.getContent() == null || m.getContent().isBlank()) {
                continue;
            }
            if (!"user".equals(m.getRole()) && !"assistant".equals(m.getRole())) {
                continue;
            }
            ChatMessage copy = new ChatMessage();
            copy.setRole(m.getRole());
            copy.setContent(m.getContent().length() > 600 ? m.getContent().substring(0, 600) : m.getContent());
            result.add(copy);
        }
        while (result.size() > 8) {
            result.remove(0);
        }
        while (!result.isEmpty() && !"user".equals(result.get(0).getRole())) {
            result.remove(0);
        }
        while (!result.isEmpty() && !"user".equals(result.get(result.size() - 1).getRole())) {
            result.remove(result.size() - 1);
        }
        return result;
    }

    private String askAi(List<ChatMessage> messages) throws Exception {
        List<Map<String, String>> apiMessages = new ArrayList<>();
        for (ChatMessage m : messages) {
            Map<String, String> item = new LinkedHashMap<>();
            item.put("role", m.getRole());
            item.put("content", m.getContent());
            apiMessages.add(item);
        }
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("model", model);
        body.put("max_tokens", 500);
        body.put("system", buildSystemPrompt());
        body.put("messages", apiMessages);

        HttpRequest request = HttpRequest.newBuilder(URI.create(API_URL))
                .timeout(Duration.ofSeconds(30))
                .header("content-type", "application/json")
                .header("x-api-key", apiKey)
                .header("anthropic-version", "2023-06-01")
                .POST(HttpRequest.BodyPublishers.ofString(mapper.writeValueAsString(body)))
                .build();
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) {
            throw new IllegalStateException("AI API returned status " + response.statusCode());
        }
        JsonNode root = mapper.readTree(response.body());
        JsonNode first = root.path("content").path(0);
        String text = first.path("text").asText("");
        if (text.isBlank()) {
            throw new IllegalStateException("AI API returned an empty answer");
        }
        return text.trim();
    }

    /** Everything the assistant is allowed to know: the real data of our site. */
    private String buildSystemPrompt() {
        StringBuilder sb = new StringBuilder();
        sb.append("You are the virtual assistant of SkyLux, a company in Kyrgyzstan that rents helicopters, ")
          .append("sells helicopters and organizes helicopter tours. Answer ONLY with the information below. ")
          .append("If the answer is not in the information, say that you do not know and suggest to contact the manager ")
          .append("(WhatsApp or email below). Reply in the same language as the last user message. Be friendly and short ")
          .append("(maximum 120 words). Never invent prices, dates, places or rules. All prices are in USD. ")
          .append("Tours and helicopter flights are booked and paid on the website. A helicopter purchase is done by ")
          .append("sending a request, then a manager contacts the customer. Page links: tour /tours/ID, rent /rent/ID, ")
          .append("buy /buy/ID, consultation /consultation.\n\n");

        sb.append("TOURS:\n");
        for (Tour t : tourService.findActive("en", null)) {
            sb.append("- Tour ").append(t.getId()).append(": ").append(t.getTitle())
              .append(" | region: ").append(t.getRegion() == null ? "" : t.getRegion().getName())
              .append(" | ").append(t.getDurationDays()).append(" day(s)")
              .append(" | adult $").append(t.getPricePerPerson())
              .append(" | child $").append(t.getChildPrice())
              .append(" | ").append(t.getSummary())
              .append(" | bring: ").append(t.getTips())
              .append(" | dates: ");
            for (TourDeparture d : t.getDepartures()) {
                sb.append(d.getStartDate()).append(" (").append(d.getSeatsLeft()).append(" seats left); ");
            }
            sb.append("\n");
        }

        sb.append("\nHELICOPTERS:\n");
        for (Helicopter h : helicopterService.findAll("en")) {
            sb.append("- Helicopter ").append(h.getId()).append(": ").append(h.getFullName())
              .append(" | ").append(h.getSeats()).append(" seats | range ").append(h.getRangeKm()).append(" km | speed ")
              .append(h.getCruiseSpeedKmh()).append(" km/h");
            if (h.isForRent()) {
                sb.append(" | rent $").append(h.getRentPricePerHour()).append(" per hour");
            }
            if (h.isForSale()) {
                sb.append(" | for sale $").append(h.getSalePrice());
            }
            sb.append(" | ").append(h.getDescription()).append("\n");
        }

        sb.append("\nFAQ:\n");
        for (FaqItem f : faqService.findAll("en")) {
            sb.append("Q: ").append(f.getQuestion()).append("\nA: ").append(f.getAnswer()).append("\n");
        }

        Map<String, String> s = settingsService.findAll();
        sb.append("\nCONTACTS: WhatsApp ").append(s.getOrDefault("whatsapp", ""))
          .append(" | email ").append(s.getOrDefault("email", ""))
          .append(" | phone ").append(s.getOrDefault("phone", ""))
          .append(" | address ").append(s.getOrDefault("address", "")).append("\n");
        return sb.toString();
    }

    /** Simple answer without AI: finds the FAQ item or tour that shares the most words with the question. */
    private String simpleAnswer(String question, Locale locale) {
        String lang = locale.getLanguage();
        Set<String> words = words(question);
        String bestAnswer = null;
        int bestScore = 0;

        for (FaqItem f : faqService.findAll(lang)) {
            int score = overlap(words, words(f.getQuestion() + " " + f.getAnswer()));
            if (score > bestScore) {
                bestScore = score;
                bestAnswer = f.getAnswer();
            }
        }
        for (Tour t : tourService.findActive(lang, null)) {
            int score = overlap(words, words(t.getTitle() + " " + t.getSummary()
                    + " " + (t.getRegion() == null ? "" : t.getRegion().getName())));
            if (score > bestScore) {
                bestScore = score;
                bestAnswer = t.getTitle() + ": " + t.getSummary() + " ($" + t.getPricePerPerson() + ")";
            }
        }
        return bestAnswer != null ? bestAnswer : messageSource.getMessage("chat.fallback", null, locale);
    }

    private Set<String> words(String text) {
        Set<String> result = new HashSet<>();
        for (String w : text.toLowerCase().split("[^\\p{L}\\p{N}]+")) {
            if (w.length() >= 3) {
                result.add(w);
            }
        }
        return result;
    }

    private int overlap(Set<String> a, Set<String> b) {
        int count = 0;
        for (String w : a) {
            if (b.contains(w)) {
                count++;
            }
        }
        return count;
    }
}
