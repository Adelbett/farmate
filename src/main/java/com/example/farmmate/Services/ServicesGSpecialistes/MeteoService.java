package com.example.farmmate.Services.ServicesGSpecialistes;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

@Service
public class MeteoService {

    public WeatherData getWeatherData(double latitude, double longitude) {
        String url = UriComponentsBuilder.fromHttpUrl("https://api.open-meteo.com/v1/forecast")
                .queryParam("latitude", latitude)
                .queryParam("longitude", longitude)
                .queryParam("hourly", "temperature_2m,relative_humidity_2m")  // Ajout de l'humidité
                .toUriString();

        RestTemplate restTemplate = new RestTemplate();
        String response = restTemplate.getForObject(url, String.class);

        try {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode root = mapper.readTree(response);
            JsonNode hourly = root.path("hourly");

            WeatherData data = new WeatherData();
            data.setTemperature((float) hourly.path("temperature_2m").get(0).asDouble()); // Température
            data.setHumidity((float) hourly.path("relative_humidity_2m").get(0).asDouble()); // Humidité

            return data;

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }


    public static class WeatherData {
        private Float temperature;
        private Float humidity;

        public Float getTemperature() {
            return temperature;
        }

        public void setTemperature(Float temperature) {
            this.temperature = temperature;
        }

        public Float getHumidity() {
            return humidity;
        }

        public void setHumidity(Float humidity) {
            this.humidity = humidity;
        }
    }
}
