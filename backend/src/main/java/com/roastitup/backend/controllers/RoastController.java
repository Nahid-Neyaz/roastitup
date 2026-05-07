package com.roastitup.backend.controllers;

import com.roastitup.backend.models.Roast;
import com.roastitup.backend.repositories.RoastRepository;
import com.roastitup.backend.services.GeminiService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
@CrossOrigin(origins = "http://127.0.0.1:5173") // Updated to match your frontend IP
public class RoastController {

    @Autowired
    private RoastRepository roastRepository;

    @Autowired
    private GeminiService geminiService;

    // --- 1. THE MANUAL FORM ENDPOINT ---
    @PostMapping("/roast/generate")
    public Roast generateRoast(@RequestBody Map<String, String> requestData) {
        String username = requestData.getOrDefault("username", "Guest User");
        String musicTaste = requestData.getOrDefault("musicTaste", "Unknown");
        String source = requestData.getOrDefault("source", "manual");

        return createAndSaveRoast(username, musicTaste, source, "https://ui-avatars.com/api/?name=" + username);
    }

    // --- 2. THE NEW SPOTIFY ENDPOINT ---
    @PostMapping("/roast/spotify")
    public Roast generateSpotifyRoast(@RequestBody Map<String, String> requestData) {
        String token = requestData.get("accessToken");
        if (token == null) {
            throw new RuntimeException("No Spotify token provided");
        }

        RestTemplate restTemplate = new RestTemplate();
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token); // Attaches your secret Spotify token to the request
        HttpEntity<String> entity = new HttpEntity<>("parameters", headers);

        try {
            // A. Fetch User Profile (For Name and Picture)
            ResponseEntity<Map> profileResponse = restTemplate.exchange(
                    "https://api.spotify.com/v1/me", HttpMethod.GET, entity, Map.class);

            String username = (String) profileResponse.getBody().get("display_name");

            // Try to get their actual Spotify profile picture
            String profileImageUrl = "https://ui-avatars.com/api/?name=" + username;
            List<Map<String, Object>> images = (List<Map<String, Object>>) profileResponse.getBody().get("images");
            if (images != null && !images.isEmpty()) {
                profileImageUrl = (String) images.get(0).get("url");
            }

            // B. Fetch Top Artists (For the Roast material)
            ResponseEntity<Map> artistsResponse = restTemplate.exchange(
                    "https://api.spotify.com/v1/me/top/artists?limit=5", HttpMethod.GET, entity, Map.class);

            List<Map<String, Object>> items = (List<Map<String, Object>>) artistsResponse.getBody().get("items");
            List<String> artistNames = new ArrayList<>();
            for (Map<String, Object> item : items) {
                artistNames.add((String) item.get("name"));
            }

            String musicTaste = String.join(", ", artistNames);
            if (musicTaste.isEmpty()) {
                musicTaste = "Literally nothing. They don't listen to music.";
            }

            // C. Send to Gemini and save!
            return createAndSaveRoast(username, musicTaste, "spotify", profileImageUrl);

        } catch (Exception e) {
            System.out.println("Spotify API Error: " + e.getMessage());
            Roast errorRoast = new Roast();
            errorRoast.setUsername("Spotify Error");
            errorRoast.setHeadline("Token Expired or Invalid");
            errorRoast.setRoastBody("We couldn't read your Spotify data. The token might have expired while we were coding. Please try logging in again!");
            errorRoast.setScore(0);
            return errorRoast;
        }
    }

    // --- 3. FETCH EXISTING ROAST ---
    @GetMapping("/roasts/{id}")
    public Roast getRoast(@PathVariable String id) {
        return roastRepository.findById(id).orElse(null);
    }

    // --- HELPER METHOD TO AVOID REPEATING AI LOGIC ---
    private Roast createAndSaveRoast(String username, String musicTaste, String source, String profileImageUrl) {
        Roast roast = new Roast();
        roast.setUsername(username);
        roast.setSource(source);
        roast.setProfileImageUrl(profileImageUrl);

        try {
            Map<String, String> aiResponse = geminiService.generateRoast(username, musicTaste);
            roast.setHeadline(aiResponse.get("headline"));
            roast.setRoastBody(aiResponse.get("roastBody"));
            roast.setDatingLife(aiResponse.get("datingLife"));
            roast.setScore((int) (Math.random() * 100)); // Random score

        } catch (Exception e) {
            roast.setHeadline("AI is Exhausted");
            roast.setRoastBody("The AI is currently hiding in a corner because your music taste was too overwhelming. Try again in a minute!");
            roast.setDatingLife("Try again later");
            roast.setScore(0);
        }

        return roastRepository.save(roast);
    }
}