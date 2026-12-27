package com.example.vehiclerental.vehicle;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
public class VehicleService {
    public record PageResult(List<Vehicle> content, int totalPages) implements Serializable {}

    private final VehicleRepository repo;
    public VehicleService(VehicleRepository repo) { this.repo = repo; }

    @Cacheable("vehicles")
    public PageResult search(String q, String type, int page) {
        var result = repo.search(q, type, PageRequest.of(page, 9, Sort.by("id")));
        return new PageResult(new ArrayList<>(result.getContent()), result.getTotalPages());
    }

    @CacheEvict(value = "vehicles", allEntries = true)
    public Vehicle save(Vehicle v) { return repo.save(v); }

    @CacheEvict(value = "vehicles", allEntries = true)
    public void delete(Vehicle v) { repo.delete(v); }
}
