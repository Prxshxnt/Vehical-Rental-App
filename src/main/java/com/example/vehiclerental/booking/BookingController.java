package com.example.vehiclerental.booking;

import java.time.LocalDate;
import java.util.List;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {
    private final BookingService service;
    public BookingController(BookingService service) { this.service = service; }

    public record BookingRequest(@NotNull Long vehicleId,
                                 @NotNull @FutureOrPresent LocalDate startDate,
                                 @NotNull @FutureOrPresent LocalDate endDate) {}

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Booking create(Authentication auth, @Valid @RequestBody BookingRequest r) {
        return service.create(auth.getName(), r.vehicleId(), r.startDate(), r.endDate());
    }

    public record Payment(@NotNull String paymentId, @NotNull String signature) {}

    @PostMapping("/{id}/order")
    public java.util.Map<String, Object> order(Authentication auth, @PathVariable Long id) {
        return service.order(auth.getName(), id);
    }

    @PostMapping("/{id}/verify")
    public void verify(Authentication auth, @PathVariable Long id, @Valid @RequestBody Payment p) {
        service.verify(auth.getName(), id, p.paymentId(), p.signature());
    }

    @GetMapping("/my")
    public List<Booking> mine(Authentication auth) { return service.mine(auth.getName()); }

    @GetMapping
    public List<Booking> all() { return service.all(); }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cancel(Authentication auth, @PathVariable Long id) { service.cancel(auth.getName(), id); }
}
