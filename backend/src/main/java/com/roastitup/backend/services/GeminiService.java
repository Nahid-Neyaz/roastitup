package com.roastitup.backend.services; // Make sure this matches your package!

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.*;
import java.util.*;

@Service
public class GeminiService {

    @Value("${gemini.api.key}")
    private String apiKey;

    @Value("${gemini.api.url}")
    private String apiUrl;

    public Map<String, String> generateRoast(String username, String musicTaste) {
        RestTemplate restTemplate = new RestTemplate();

        String promptText = String.format(
                "ROLE: You are 'The Ruthless Roastmaster,' a legendary insult comic. Your goal is to surgically dismantle the ego of '%s' based on their music taste: '%s'. " +
                        "CRITICAL DIRECTIVES: " +
                        "1. NO TEMPLATES. Do not mention 'IMAX screens', 'Roombas', or 'broken records'. If you use those, you lose. " +
                        "2. BE SPECIFIC. If they like Taylor Swift, roast the 'Swiftie' cult behavior. If they like obscure indie, roast their 'pretentious vinyl-sniffing' energy. " +
                        "3. TONE: Brutally honest, Gen Z / Reddit savage. Use profanity where it fits the punchline. " +
                        "4. LENGTH: Keep it punchy. 2 short, high-velocity paragraphs. " +
                        "5. FORMAT: Return ONLY a raw JSON object. " +
                        "JSON Keys: " +
                        "'headline' (A devastating 4-word title), " +
                        "'roastBody' (The roast. Use <b> for the meanest parts), " +
                        "'datingLife' (A 3-word soul-crushing reality check).",
                username, musicTaste
        );

        // 2. Build the exact JSON structure Google expects
        Map<String, Object> requestBody = new HashMap<>();
        List<Map<String, Object>> contents = new ArrayList<>();
        Map<String, Object> contentPart = new HashMap<>();
        Map<String, Object> textPart = new HashMap<>();

        textPart.put("text", promptText);
        contentPart.put("parts", List.of(textPart));
        contents.add(contentPart);
        requestBody.put("contents", contents);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Map<String, Object>> requestEntity = new HttpEntity<>(requestBody, headers);

        try {
            // 3. Send the request to Google!
            ResponseEntity<Map> response = restTemplate.postForEntity(
                    apiUrl + "?key=" + apiKey,
                    requestEntity,
                    Map.class
            );

            // 4. Dig through Google's complex response to find our text
            Map<String, Object> responseBody = response.getBody();
            List<Map<String, Object>> candidates = (List<Map<String, Object>>) responseBody.get("candidates");
            Map<String, Object> content = (Map<String, Object>) candidates.get(0).get("content");
            List<Map<String, Object>> parts = (List<Map<String, Object>>) content.get("parts");
            String rawAiText = (String) parts.get(0).get("text");

            // 5. Clean it up and turn it into a usable map for our Controller
            rawAiText = rawAiText.replace("```json", "").replace("```", "").trim();

            // Note: In a production app, we would use Jackson ObjectMapper here,
            // but we are hacking it into a map for simplicity right now!
            Map<String, String> result = new HashMap<>();

            // Extract values using simple string manipulation (assuming AI followed instructions)
            result.put("headline", extractJsonValue(rawAiText, "headline"));
            result.put("roastBody", extractJsonValue(rawAiText, "roastBody"));
            result.put("datingLife", extractJsonValue(rawAiText, "datingLife"));

            return result;

        } catch (Exception e) {
            System.out.println("AI Error: " + e.getMessage());
            Map<String, String> fallback = new HashMap<>();
            fallback.put("headline", "Error 500: Too Basic");
            fallback.put("roastBody", "The AI literally crashed trying to comprehend how boring this music taste is.");
            fallback.put("datingLife", "Try again later");
            return fallback;
        }
    }

    // A tiny helper to pluck the values out of the AI's JSON string
    private String extractJsonValue(String json, String key) {
        try {
            String searchKey = "\"" + key + "\":";
            int startIndex = json.indexOf(searchKey) + searchKey.length();
            int startQuote = json.indexOf("\"", startIndex) + 1;

            // Find the end quote, taking care not to hit escaped quotes
            int endQuote = startQuote;
            while (endQuote < json.length()) {
                if (json.charAt(endQuote) == '\"' && json.charAt(endQuote - 1) != '\\') break;
                endQuote++;
            }
            return json.substring(startQuote, endQuote);
        } catch (Exception e) {
            return "Data missing";
        }
    }
}