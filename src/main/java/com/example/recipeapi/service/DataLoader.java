package com.example.recipeapi.service;

import com.example.recipeapi.model.Recipe;
import com.example.recipeapi.repository.RecipeRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.util.List;
import java.util.Map;

@Component
public class DataLoader implements CommandLineRunner {
    private final RecipeRepository recipeRepository;
    private final ObjectMapper objectMapper;

    public DataLoader(RecipeRepository recipeRepository, ObjectMapper objectMapper) {
        this.recipeRepository = recipeRepository;
        this.objectMapper = objectMapper;
    }

    @Override
    public void run(String... args) throws Exception {
        if (recipeRepository.count() > 0) return;

        ClassPathResource resource = new ClassPathResource("recipes.json");
        if (!resource.exists()) return;

        try (InputStream is = resource.getInputStream()) {
            List<JsonNode> nodes = objectMapper.readValue(is, new TypeReference<List<JsonNode>>(){});
            for (JsonNode node : nodes) {
                Recipe recipe = new Recipe();
                recipe.setCuisine(asText(node, "cuisine"));
                recipe.setTitle(asText(node, "title"));
                recipe.setRating(asFloat(node, "rating"));
                recipe.setPrepTime(asInt(node, "prep_time"));
                recipe.setCookTime(asInt(node, "cook_time"));
                recipe.setTotalTime(asInt(node, "total_time"));
                recipe.setDescription(asText(node, "description"));
                recipe.setNutrients(asMap(node.get("nutrients")));
                recipe.setServes(asText(node, "serves"));
                recipeRepository.save(recipe);
            }
        }
    }

    private String asText(JsonNode node, String field) {
        if (node == null || node.get(field) == null || node.get(field).isNull()) return null;
        JsonNode v = node.get(field);
        return v.isTextual() ? v.asText() : v.toString();
    }

    private Float asFloat(JsonNode node, String field) {
        if (node == null || node.get(field) == null || node.get(field).isNull()) return null;
        JsonNode v = node.get(field);
        try {
            if (v.isNumber()) return v.floatValue();
            String s = v.asText();
            if (s == null) return null;
            s = s.trim();
            if (s.equalsIgnoreCase("NaN") || s.isEmpty()) return null;
            return Float.parseFloat(s);
        } catch (Exception e) {
            return null;
        }
    }

    private Integer asInt(JsonNode node, String field) {
        if (node == null || node.get(field) == null || node.get(field).isNull()) return null;
        JsonNode v = node.get(field);
        try {
            if (v.isNumber()) return v.intValue();
            String s = v.asText();
            if (s == null) return null;
            s = s.trim();
            if (s.equalsIgnoreCase("NaN") || s.isEmpty()) return null;
            return Integer.parseInt(s);
        } catch (Exception e) {
            return null;
        }
    }

    private Map<String, Object> asMap(JsonNode node) {
        if (node == null || node.isNull()) return null;
        return objectMapper.convertValue(node, new TypeReference<Map<String, Object>>(){});
    }
}


