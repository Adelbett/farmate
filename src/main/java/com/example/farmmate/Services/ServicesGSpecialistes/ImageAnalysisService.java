package com.example.farmmate.Services.ServicesGSpecialistes;

import com.example.farmmate.Entities.GRdv.CriseAgricole;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;
import javax.imageio.stream.ImageOutputStream;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

@Service

public class ImageAnalysisService {

    @Value("${huggingface.api.token}")
    private String huggingFaceToken;

    @Value("${huggingface.api.blip.url:https://api-inference.huggingface.co/models/Salesforce/blip-image-captioning-large}")
    private String blipModelUrl;

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

@Autowired
    public ImageAnalysisService(RestTemplate restTemplate, ObjectMapper objectMapper) {
        this.restTemplate = restTemplate;
        this.objectMapper = objectMapper;
    }


    /**
     * Analyze the crop image and detect diseases
     * @param imageBase64 The base64 encoded image
     * @return AI-generated observations about crop disease
     */
    public String analyzeCropImage(String imageBase64) {
        try {
            // Nettoyer le base64 si nécessaire
            if (imageBase64.contains(",")) {
                imageBase64 = imageBase64.split(",")[1];
            }

            byte[] imageBytes = Base64.getDecoder().decode(imageBase64);

            // Construire l'URL avec le token
            String roboflowUrl = blipModelUrl + "?api_key=" + huggingFaceToken;

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.MULTIPART_FORM_DATA);

            // Créer le corps multipart avec l'image
            ByteArrayResource imageResource = new ByteArrayResource(imageBytes) {

                public String getFilename() {
                    return "image.jpg";
                }
            };

            MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
            body.add("file", imageResource);

            HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, headers);

            // Envoyer la requête POST à Roboflow
            ResponseEntity<String> response = restTemplate.postForEntity(roboflowUrl, requestEntity, String.class);

            return parseRoboflowResponse(response.getBody());

        } catch (Exception e) {
            e.printStackTrace();
            return "Erreur lors de l'analyse Roboflow: " + e.getMessage();
        }
    }
    private String parseRoboflowResponse(String json) {
        try {
            JsonNode root = objectMapper.readTree(json);
            if (root.has("predictions") && root.get("predictions").isArray()) {
                StringBuilder result = new StringBuilder("Maladies détectées :\n");

                for (JsonNode prediction : root.get("predictions")) {
                    String className = prediction.get("class").asText();
                    double confidence = prediction.get("confidence").asDouble() * 100;
                    result.append("- ").append(className)
                            .append(" (confiance : ").append(String.format("%.2f", confidence)).append("%)\n");
                }

                return result.toString();
            }
            return "Aucune maladie détectée.";
        } catch (Exception e) {
            return "Erreur lors de l'analyse de la réponse Roboflow.";
        }
    }

    public String resizeAndCompressImage(String imageBase64, int width, int height) throws IOException {
        byte[] decodedBytes = Base64.getDecoder().decode(imageBase64);
        BufferedImage originalImage = ImageIO.read(new ByteArrayInputStream(decodedBytes));

        // Vérification de l'image lue
        if (originalImage == null) {
            throw new IllegalArgumentException("L'image n'a pas pu être lue correctement.");
        }

        // Redimensionner l'image
        Image resizedImage = originalImage.getScaledInstance(width, height, Image.SCALE_SMOOTH);
        // Utiliser TYPE_INT_RGB au lieu de TYPE_INT_ARGB pour la compatibilité JPG
        BufferedImage bufferedResizedImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2d = bufferedResizedImage.createGraphics();
        g2d.drawImage(resizedImage, 0, 0, null);
        g2d.dispose(); // Libérer les ressources

        // Compression de l'image en format JPG
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();

        // Utiliser des paramètres de compression spécifiques pour JPG
        ImageWriter jpgWriter = ImageIO.getImageWritersByFormatName("jpg").next();
        ImageWriteParam jpgWriteParam = jpgWriter.getDefaultWriteParam();
        jpgWriteParam.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);
        jpgWriteParam.setCompressionQuality(0.8f); // Qualité de compression (0.0-1.0)

        ImageOutputStream outputStream = ImageIO.createImageOutputStream(byteArrayOutputStream);
        jpgWriter.setOutput(outputStream);
        jpgWriter.write(null, new IIOImage(bufferedResizedImage, null, null), jpgWriteParam);
        jpgWriter.dispose();
        outputStream.close();

        // Vérifier que l'image a bien été écrite dans le flux
        if (byteArrayOutputStream.size() == 0) {
            throw new IOException("Le flux de sortie est vide. L'image n'a pas été correctement écrite.");
        }

        byte[] resizedBytes = byteArrayOutputStream.toByteArray();

        // Retourner l'image compressée en Base64
        return Base64.getEncoder().encodeToString(resizedBytes);
    }





    /**
     * Enhance the AI description to focus on agricultural disease information
     */
    private String enhanceDescription(String description) {
        if (description == null || description.trim().isEmpty()) {
            return "Aucune information détectée. Veuillez fournir une image plus claire.";
        }

        // If the description doesn't mention disease or problem
        if (!description.toLowerCase().contains("disease") &&
                !description.toLowerCase().contains("pest") &&
                !description.toLowerCase().contains("symptom") &&
                !description.toLowerCase().contains("maladie") &&
                !description.toLowerCase().contains("parasite")) {

            return description + "\n\nPossible problèmes agricoles: Impossible de détecter clairement une maladie. " +
                    "Considérez prendre des photos plus détaillées des zones affectées.";
        }

        return description;
    }
}
