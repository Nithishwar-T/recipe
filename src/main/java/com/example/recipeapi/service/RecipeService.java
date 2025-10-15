package com.example.recipeapi.service;

import com.example.recipeapi.dto.RecipeResponse;
import com.example.recipeapi.model.Recipe;
import com.example.recipeapi.repository.RecipeRepository;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;

@Service
public class RecipeService {
    private final RecipeRepository recipeRepository;

    public RecipeService(RecipeRepository recipeRepository) {
        this.recipeRepository = recipeRepository;
    }

    public Page<RecipeResponse> getAll(int page, int limit) {
        Pageable pageable = PageRequest.of(Math.max(page - 1, 0), limit, Sort.by(Sort.Direction.DESC, "rating"));
        return recipeRepository.findAll(pageable).map(RecipeResponse::fromEntity);
    }

    public List<RecipeResponse> search(Map<String, String> params) {
        Specification<Recipe> spec = buildSpecification(params);
        Sort sort = Sort.by(Sort.Direction.DESC, "rating");
        List<Recipe> results = recipeRepository.findAll(spec, sort);
        return results.stream().map(RecipeResponse::fromEntity).toList();
    }

    private Specification<Recipe> buildSpecification(Map<String, String> params) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            Optional.ofNullable(params.get("title")).ifPresent(title ->
                    predicates.add(cb.like(cb.lower(root.get("title")), "%" + title.toLowerCase() + "%"))
            );

            Optional.ofNullable(params.get("cuisine")).ifPresent(cuisine ->
                    predicates.add(cb.equal(root.get("cuisine"), cuisine))
            );

            addNumericPredicate(params.get("rating"), root.get("rating"), cb).ifPresent(predicates::add);
            addNumericPredicate(params.get("total_time"), root.get("totalTime"), cb).ifPresent(predicates::add);

            // calories from nutrients JSON: assume stored as string like "389 kcal"; parse number via function indexOf
            String caloriesExpr = params.get("calories");
            if (caloriesExpr != null && !caloriesExpr.isBlank()) {
                // Use JSON_EXTRACT on MySQL json column -> returns string; we attempt to cast numeric prefix
                // Build predicate using criteriaBuilder function
                // Example: CAST(JSON_UNQUOTE(JSON_EXTRACT(nutrients, '$.calories')) AS CHAR)
                var jsonExtract = cb.function("JSON_UNQUOTE", String.class,
                        cb.function("JSON_EXTRACT", String.class, root.get("nutrients"), cb.literal("$.calories"))
                );
                var numericPrefix = cb.function("SUBSTRING_INDEX", String.class, jsonExtract, cb.literal(" "), cb.literal(1));
                var castNum = cb.function("CAST", Double.class, numericPrefix, cb.literal("AS DECIMAL(10,2)"));
                Predicate p = buildNumericPredicateForFunction(caloriesExpr, castNum, cb);
                if (p != null) predicates.add(p);
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    private Optional<Predicate> addNumericPredicate(String expr, jakarta.persistence.criteria.Expression<? extends Number> path, jakarta.persistence.criteria.CriteriaBuilder cb) {
        if (expr == null || expr.isBlank()) return Optional.empty();
        Predicate p = buildNumericPredicate(expr, path, cb);
        return Optional.ofNullable(p);
    }

    private Predicate buildNumericPredicate(String expr, jakarta.persistence.criteria.Expression<? extends Number> path, jakarta.persistence.criteria.CriteriaBuilder cb) {
        String trimmed = expr.trim();
        if (trimmed.startsWith(">=")) {
            Double v = parseDoubleSafe(trimmed.substring(2));
            if (v == null) return null;
            return cb.ge(path.as(Double.class), v);
        } else if (trimmed.startsWith("<=")) {
            Double v = parseDoubleSafe(trimmed.substring(2));
            if (v == null) return null;
            return cb.le(path.as(Double.class), v);
        } else if (trimmed.startsWith(">") ) {
            Double v = parseDoubleSafe(trimmed.substring(1));
            if (v == null) return null;
            return cb.gt(path.as(Double.class), v);
        } else if (trimmed.startsWith("<") ) {
            Double v = parseDoubleSafe(trimmed.substring(1));
            if (v == null) return null;
            return cb.lt(path.as(Double.class), v);
        } else if (trimmed.startsWith("=")) {
            Double v = parseDoubleSafe(trimmed.substring(1));
            if (v == null) return null;
            return cb.equal(path.as(Double.class), v);
        } else {
            Double v = parseDoubleSafe(trimmed);
            if (v == null) return null;
            return cb.equal(path.as(Double.class), v);
        }
    }

    private Predicate buildNumericPredicateForFunction(String expr, jakarta.persistence.criteria.Expression<Double> funcExpr, jakarta.persistence.criteria.CriteriaBuilder cb) {
        String trimmed = expr.trim();
        if (trimmed.startsWith(">=")) {
            Double v = parseDoubleSafe(trimmed.substring(2));
            if (v == null) return null;
            return cb.ge(funcExpr, v);
        } else if (trimmed.startsWith("<=")) {
            Double v = parseDoubleSafe(trimmed.substring(2));
            if (v == null) return null;
            return cb.le(funcExpr, v);
        } else if (trimmed.startsWith(">") ) {
            Double v = parseDoubleSafe(trimmed.substring(1));
            if (v == null) return null;
            return cb.gt(funcExpr, v);
        } else if (trimmed.startsWith("<") ) {
            Double v = parseDoubleSafe(trimmed.substring(1));
            if (v == null) return null;
            return cb.lt(funcExpr, v);
        } else if (trimmed.startsWith("=")) {
            Double v = parseDoubleSafe(trimmed.substring(1));
            if (v == null) return null;
            return cb.equal(funcExpr, v);
        } else {
            Double v = parseDoubleSafe(trimmed);
            if (v == null) return null;
            return cb.equal(funcExpr, v);
        }
    }

    private Double parseDoubleSafe(String s) {
        try {
            if (s == null) return null;
            String t = s.trim();
            if (t.equalsIgnoreCase("NaN") || t.isEmpty()) return null;
            return Double.parseDouble(t);
        } catch (Exception e) {
            return null;
        }
    }
}


