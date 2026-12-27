package com.example.vehiclerental.vehicle;

import java.math.BigDecimal;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/vehicles")
public class VehicleController {
    private final VehicleRepository repo;
    private final VehicleService service;
    public VehicleController(VehicleRepository repo, VehicleService service) {
        this.repo = repo; this.service = service;
    }

    public record VehicleRequest(@NotBlank @Size(max = 100) String name,
                                 @NotBlank @Size(max = 30) String type,
                                 @NotNull @Positive @Digits(integer = 8, fraction = 2) BigDecimal pricePerDay,
                                 boolean available) {}

    @GetMapping
    public VehicleService.PageResult list(@RequestParam(defaultValue = "") String q,
                                          @RequestParam(defaultValue = "") String type,
                                          @RequestParam(defaultValue = "0") int page) {
        return service.search(q, type, Math.max(page, 0));
    }

    @GetMapping("/{id}")
    public Vehicle get(@PathVariable Long id) {
        return repo.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Vehicle not found"));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Vehicle create(@Valid @RequestBody VehicleRequest r) {
        return service.save(new Vehicle(r.name(), r.type(), r.pricePerDay(), r.available()));
    }

    @PutMapping("/{id}")
    public Vehicle update(@PathVariable Long id, @Valid @RequestBody VehicleRequest r) {
        var v = get(id);
        v.update(r.name(), r.type(), r.pricePerDay(), r.available());
        return service.save(v);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) { service.delete(get(id)); }
}
