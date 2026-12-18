package com.example.travel.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Component;

import com.example.travel.dto.PackageRequest;
import com.example.travel.exception.ApiException;
import com.example.travel.model.Category;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

/** Turns a raw JSON body into a validated {@link PackageRequest}. */
@Component
public class PackageValidator {

    private static final List<String> FIELDS = List.of(
            "name", "destination", "category", "pricePerPerson", "durationDays", "includesFlight");

    private final ObjectMapper mapper = new ObjectMapper()
            .enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS);

    /**
     * @param full true for POST/PUT (all fields required); false for PATCH
     *             (at least one recognised field, each one validated).
     */
    public PackageRequest parse(String raw, boolean full) {
        JsonNode b = readObject(raw);

        if (!full && FIELDS.stream().noneMatch(b::has)) {
            throw ApiException.badRequest("at least one field is required");
        }

        String name = null, destination = null;
        Category category = null;
        Double price = null;
        Integer days = null;
        Boolean flight = null;

        if (present(b, "name", full)) name = text(b.get("name"), "name", 3, 60);
        if (present(b, "destination", full)) destination = text(b.get("destination"), "destination", 2, 40);

        if (present(b, "category", full)) {
            JsonNode n = b.get("category");
            category = n.isTextual() ? Category.fromValue(n.asText()) : null;
            if (category == null) throw ApiException.badRequest("invalid category");
        }

        if (present(b, "pricePerPerson", full)) {
            JsonNode n = b.get("pricePerPerson");
            if (!n.isNumber()) throw ApiException.badRequest("pricePerPerson must be a number");
            double d = n.doubleValue();
            if (!(d > 0) || d > 200000) {
                throw ApiException.badRequest("pricePerPerson must be greater than 0 and at most 200000");
            }
            price = d;
        }

        if (present(b, "durationDays", full)) {
            JsonNode n = b.get("durationDays");
            if (!n.isNumber()) throw ApiException.badRequest("durationDays must be a number");
            BigDecimal bd = n.decimalValue();
            if (bd.stripTrailingZeros().scale() > 0) {
                throw ApiException.badRequest("durationDays must be a whole number");
            }
            if (bd.compareTo(BigDecimal.ONE) < 0 || bd.compareTo(BigDecimal.valueOf(60)) > 0) {
                throw ApiException.badRequest("durationDays must be between 1 and 60");
            }
            days = bd.intValue();
        }

        if (present(b, "includesFlight", full)) {
            JsonNode n = b.get("includesFlight");
            if (!n.isBoolean()) throw ApiException.badRequest("includesFlight must be a boolean");
            flight = n.booleanValue();
        }

        return new PackageRequest(name, destination, category, price, days, flight);
    }

    private JsonNode readObject(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            throw ApiException.badRequest("request body is required");
        }
        JsonNode node;
        try {
            node = mapper.readTree(raw);
        } catch (JsonProcessingException e) {
            throw ApiException.badRequest("malformed JSON");
        }
        if (node == null || !node.isObject()) {
            throw ApiException.badRequest("body must be a JSON object");
        }
        return node;
    }

    private boolean present(JsonNode b, String field, boolean full) {
        if (b.has(field)) return true;
        if (full) throw ApiException.badRequest(field + " is required");
        return false;
    }

    private String text(JsonNode n, String field, int min, int max) {
        if (!n.isTextual()) throw ApiException.badRequest(field + " must be a string");
        String s = n.asText().trim();
        if (s.length() < min || s.length() > max) {
            throw ApiException.badRequest(field + " must be " + min + " to " + max + " characters");
        }
        return s;
    }
}
