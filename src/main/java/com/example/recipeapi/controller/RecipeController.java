package com.example.recipeapi.controller;

import com.example.recipeapi.dto.RecipeResponse;
import com.example.recipeapi.service.RecipeService;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/recipes")
public class RecipeController {
    private final RecipeService recipeService;

    public RecipeController(RecipeService recipeService) {
        this.recipeService = recipeService;
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> getAll(
            @RequestParam(name = "page", defaultValue = "1") int page,
            @RequestParam(name = "limit", defaultValue = "10") int limit
    ) {
        Page<RecipeResponse> result = recipeService.getAll(page, limit);
        Map<String, Object> body = new HashMap<>();
        body.put("page", page);
        body.put("limit", limit);
        body.put("total", result.getTotalElements());
        body.put("data", result.getContent());
        return ResponseEntity.ok(body);
    }

    @GetMapping("/search")
    public ResponseEntity<List<RecipeResponse>> search(
            @RequestParam Map<String, String> params
    ) {
        List<RecipeResponse> results = recipeService.search(params);
        return ResponseEntity.ok(results);
    }
}


