package com.example.farmmate.Services.ServicesGSpecialistes;


import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
@Service
public class GeocodingService {

    public Coordinates getCoordinates(String location) {
        String url = "https://nominatim.openstreetmap.org/search?q=" + location + "&format=json&limit=1";

        RestTemplate restTemplate = new RestTemplate();

        HttpHeaders headers = new HttpHeaders();
        headers.set("User-Agent", "farmmate-app"); // Obligatoire pour l’API Nominatim
        HttpEntity<String> entity = new HttpEntity<>(headers);

        ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.GET, entity, String.class);

        try {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode array = mapper.readTree(response.getBody());

            if (array.isArray() && array.size() > 0) {
                JsonNode result = array.get(0);
                double lat = result.path("lat").asDouble();
                double lon = result.path("lon").asDouble();
                return new Coordinates(lat, lon);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return null;
    }

    public String getLieuFromCoordinates(double latitude, double longitude) {
        String url = "https://nominatim.openstreetmap.org/reverse?format=json&lat=" + latitude + "&lon=" + longitude;

        RestTemplate restTemplate = new RestTemplate();

        HttpHeaders headers = new HttpHeaders();
        headers.set("User-Agent", "farmmate-app"); // Toujours requis
        HttpEntity<String> entity = new HttpEntity<>(headers);

        ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.GET, entity, String.class);

        try {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode json = mapper.readTree(response.getBody());

            JsonNode address = json.path("address");

            // Tu peux adapter ici selon le niveau de détail que tu veux (ville, région, etc.)
            if (address.has("village")) return address.get("village").asText();
            if (address.has("town")) return address.get("town").asText();
            if (address.has("city")) return address.get("city").asText();
            if (address.has("state")) return address.get("state").asText();
            if (address.has("country")) return address.get("country").asText();

        } catch (Exception e) {
            e.printStackTrace();
        }

        return "Lieu inconnu";
    }

    public static class Coordinates {
        private final double latitude;
        private final double longitude;

        public Coordinates(double latitude, double longitude) {
            this.latitude = latitude;
            this.longitude = longitude;
        }

        public double getLatitude() { return latitude; }
        public double getLongitude() { return longitude; }
    }
}
