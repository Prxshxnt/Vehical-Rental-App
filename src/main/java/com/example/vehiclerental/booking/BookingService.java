package com.example.vehiclerental.booking;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import com.example.vehiclerental.user.UserRepository;
import com.example.vehiclerental.vehicle.VehicleRepository;

@Service
public class BookingService {
    private final BookingRepository bookings;
    private final VehicleRepository vehicles;
    private final UserRepository users;

    public BookingService(BookingRepository bookings, VehicleRepository vehicles, UserRepository users) {
        this.bookings = bookings; this.vehicles = vehicles; this.users = users;
    }

    @org.springframework.beans.factory.annotation.Autowired
    private org.springframework.context.ApplicationEventPublisher events;
    @org.springframework.beans.factory.annotation.Autowired
    private RazorpayClient razorpay;

    /** Start and end day are both charged. */
    static BigDecimal cost(BigDecimal perDay, LocalDate start, LocalDate end) {
        if (end.isBefore(start)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "End date is before start date");
        }
        return perDay.multiply(BigDecimal.valueOf(ChronoUnit.DAYS.between(start, end) + 1));
    }

    @Transactional
    public Booking create(String email, Long vehicleId, LocalDate start, LocalDate end) {
        var vehicle = vehicles.findById(vehicleId).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Vehicle not found"));
        if (!vehicle.isAvailable()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Vehicle is not available");
        }
        var user = users.findByEmail(email).orElseThrow();
        // the database constraint rejects overlapping dates
        var booking = new Booking(user.getId(), vehicleId, start, end,
                cost(vehicle.getPricePerDay(), start, end));
        if (razorpay.enabled()) booking.awaitPayment();
        bookings.saveAndFlush(booking);
        if (!razorpay.enabled()) notifyConfirmed(email, booking);
        return booking;
    }

    private void notifyConfirmed(String email, Booking b) {
        events.publishEvent(new com.example.vehiclerental.notify.BookingEmail(email,
                "Booking #" + b.getId() + " confirmed: " + b.getStartDate() + " to " + b.getEndDate()));
    }

    private Booking own(String email, Long id) {
        Long userId = users.findByEmail(email).orElseThrow().getId();
        return bookings.findById(id).filter(b -> b.getUserId().equals(userId)).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Booking not found"));
    }

    @Transactional
    public java.util.Map<String, Object> order(String email, Long id) {
        var b = own(email, id);
        if (b.getStatus() != Booking.Status.PENDING) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Booking is not awaiting payment");
        }
        if (b.getRazorpayOrderId() == null) b.setRazorpayOrderId(razorpay.createOrder(b.getId(), b.getTotalCost()));
        return java.util.Map.of("orderId", b.getRazorpayOrderId(), "key", razorpay.keyId());
    }

    @Transactional
    public void verify(String email, Long id, String paymentId, String signature) {
        var b = own(email, id);
        if (b.getRazorpayOrderId() == null || !razorpay.valid(b.getRazorpayOrderId(), paymentId, signature)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Payment verification failed");
        }
        if (bookings.confirm(id) == 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Booking is no longer pending. Contact support");
        }
        notifyConfirmed(email, b);
    }

    @org.springframework.scheduling.annotation.Scheduled(fixedDelay = 60000)
    public void expire() { bookings.expirePending(); }

    public List<Booking> mine(String email) {
        return bookings.findByUserId(users.findByEmail(email).orElseThrow().getId());
    }

    public List<Booking> all() { return bookings.findAll(); }

    @Transactional
    public void cancel(String email, Long id) {
        Long userId = users.findByEmail(email).orElseThrow().getId();
        var booking = bookings.findById(id).filter(b -> b.getUserId().equals(userId)).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Booking not found"));
        booking.cancel();
    }
}
