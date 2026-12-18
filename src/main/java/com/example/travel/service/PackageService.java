package com.example.travel.service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.example.travel.dto.ListQuery;
import com.example.travel.dto.PackageRequest;
import com.example.travel.dto.PackageResponse;
import com.example.travel.dto.PageResponse;
import com.example.travel.exception.ApiException;
import com.example.travel.model.TravelPackage;

/** In-memory storage and business logic. No database. */
@Service
public class PackageService {

    private final List<TravelPackage> store = new ArrayList<>();
    private long nextId = 1;

    public synchronized PackageResponse create(PackageRequest req) {
        TravelPackage p = new TravelPackage(nextId++);
        apply(p, req);
        store.add(p);
        return PackageResponse.from(p);
    }

    public synchronized PackageResponse get(String id) {
        return PackageResponse.from(find(id));
    }

    /** Throws 404 when the id is unknown. */
    public synchronized void requireExists(String id) {
        find(id);
    }

    public synchronized PackageResponse replace(String id, PackageRequest req) {
        TravelPackage p = find(id);
        apply(p, req);
        return PackageResponse.from(p);
    }

    public synchronized PackageResponse patch(String id, PackageRequest req) {
        TravelPackage p = find(id);
        apply(p, req);
        return PackageResponse.from(p);
    }

    public synchronized void delete(String id) {
        store.remove(find(id));
    }

    public PageResponse<PackageResponse> list(ListQuery q) {
        List<TravelPackage> snapshot;
        synchronized (this) {
            snapshot = new ArrayList<>(store);
        }

        String needle = q.search() == null ? null : q.search().toLowerCase();

        List<TravelPackage> result = snapshot.stream()
                .filter(p -> q.category() == null || p.getCategory() == q.category())
                .filter(p -> q.includesFlight() == null || p.isIncludesFlight() == q.includesFlight())
                .filter(p -> q.minPrice() == null || p.getPricePerPerson() >= q.minPrice())
                .filter(p -> q.maxPrice() == null || p.getPricePerPerson() <= q.maxPrice())
                .filter(p -> needle == null
                        || p.getName().toLowerCase().contains(needle)
                        || p.getDestination().toLowerCase().contains(needle))
                .collect(Collectors.toCollection(ArrayList::new));

        if (q.sort() != null) {
            Comparator<TravelPackage> cmp;
            switch (q.sort()) {
                case "name":
                    cmp = Comparator.comparing(TravelPackage::getName, String.CASE_INSENSITIVE_ORDER);
                    break;
                case "pricePerPerson":
                    cmp = Comparator.comparingDouble(TravelPackage::getPricePerPerson);
                    break;
                default:
                    cmp = Comparator.comparingInt(TravelPackage::getDurationDays);
            }
            if (q.desc()) cmp = cmp.reversed();
            result.sort(cmp); // stable: ties keep creation order
        }

        long total = result.size();
        long limit = q.limit();
        long totalPages = (total + limit - 1) / limit;
        long from = (q.page() - 1) * limit;

        List<PackageResponse> data = new ArrayList<>();
        if (from < total) {
            long to = Math.min(total, from + limit);
            for (int i = (int) from; i < to; i++) {
                data.add(PackageResponse.from(result.get(i)));
            }
        }
        return new PageResponse<>(data, q.page(), limit, total, totalPages);
    }

    // ---------------------------------------------------------------- helpers
    private TravelPackage find(String id) {
        long n;
        try {
            n = Long.parseLong(id);
        } catch (NumberFormatException e) {
            throw ApiException.notFound("Record not found");
        }
        for (TravelPackage p : store) {
            if (p.getId() == n) return p;
        }
        throw ApiException.notFound("Record not found");
    }

    /** Copies every non-null value from the request onto the entity. */
    private void apply(TravelPackage p, PackageRequest r) {
        if (r.name() != null) p.setName(r.name());
        if (r.destination() != null) p.setDestination(r.destination());
        if (r.category() != null) p.setCategory(r.category());
        if (r.pricePerPerson() != null) p.setPricePerPerson(r.pricePerPerson());
        if (r.durationDays() != null) p.setDurationDays(r.durationDays());
        if (r.includesFlight() != null) p.setIncludesFlight(r.includesFlight());
    }
}
