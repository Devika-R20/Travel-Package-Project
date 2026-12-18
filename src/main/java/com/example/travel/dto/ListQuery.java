package com.example.travel.dto;

import java.math.BigInteger;
import java.util.Map;
import java.util.Set;

import com.example.travel.exception.ApiException;
import com.example.travel.model.Category;

/** Parsed and validated query parameters for GET /api/packages. */
public record ListQuery(
        long page,
        long limit,
        Category category,
        Boolean includesFlight,
        Double minPrice,
        Double maxPrice,
        String search,
        String sort,
        boolean desc) {

    private static final Set<String> SORT_FIELDS = Set.of("name", "pricePerPerson", "durationDays");
    private static final String NUMBER_RE = "[+-]?(\\d+\\.?\\d*|\\.\\d+)([eE][+-]?\\d+)?";

    public static ListQuery from(Map<String, String> q) {
        long page = q.containsKey("page") ? positiveInt(q.get("page"), "page") : 1;
        long limit = 10;
        if (q.containsKey("limit")) {
            limit = positiveInt(q.get("limit"), "limit");
            if (limit > 50) throw ApiException.badRequest("limit must be at most 50");
        }

        Category category = null;
        if (q.containsKey("category")) {
            category = Category.fromValue(q.get("category"));
            if (category == null) throw ApiException.badRequest("invalid category");
        }

        Boolean flight = null;
        if (q.containsKey("includesFlight")) {
            String f = q.get("includesFlight");
            if ("true".equals(f)) flight = true;
            else if ("false".equals(f)) flight = false;
            else throw ApiException.badRequest("includesFlight must be true or false");
        }

        Double min = q.containsKey("minPricePerPerson") ? number(q.get("minPricePerPerson"), "minPricePerPerson") : null;
        Double max = q.containsKey("maxPricePerPerson") ? number(q.get("maxPricePerPerson"), "maxPricePerPerson") : null;

        String sort = q.get("sort");
        if (sort != null && !SORT_FIELDS.contains(sort)) {
            throw ApiException.badRequest("invalid sort field");
        }

        boolean desc = false;
        if (q.containsKey("order")) {
            String o = q.get("order");
            if ("desc".equals(o)) desc = true;
            else if (!"asc".equals(o)) throw ApiException.badRequest("order must be asc or desc");
        }

        String search = q.get("search");
        if (search != null) {
            search = search.trim();
            if (search.isEmpty()) search = null;
        }

        return new ListQuery(page, limit, category, flight, min, max, search, sort, desc);
    }

    private static long positiveInt(String s, String name) {
        if (s == null || !s.matches("\\d+")) {
            throw ApiException.badRequest(name + " must be a positive integer");
        }
        BigInteger bi = new BigInteger(s);
        if (bi.signum() == 0) throw ApiException.badRequest(name + " must be a positive integer");
        return bi.min(BigInteger.valueOf(Long.MAX_VALUE / 100)).longValue();
    }

    private static double number(String s, String name) {
        if (s == null || !s.trim().matches(NUMBER_RE)) {
            throw ApiException.badRequest(name + " must be a number");
        }
        return Double.parseDouble(s.trim());
    }
}
