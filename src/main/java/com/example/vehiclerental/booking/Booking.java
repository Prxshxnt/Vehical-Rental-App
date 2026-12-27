package com.example.vehiclerental.booking;

import java.math.BigDecimal;
import java.time.LocalDate;
import jakarta.persistence.*;

@Entity @Table(name = "bookings")
public class Booking {
    public enum Status { PENDING, CONFIRMED, CANCELLED }

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long userId;
    private Long vehicleId;
    private LocalDate startDate;
    private LocalDate endDate;
    private BigDecimal totalCost;
    @Enumerated(EnumType.STRING)
    private Status status = Status.CONFIRMED;

    private String razorpayOrderId;

    protected Booking() {}
    public void awaitPayment() { status = Status.PENDING; }
    public void setRazorpayOrderId(String id) { razorpayOrderId = id; }
    public String getRazorpayOrderId() { return razorpayOrderId; }
    public Booking(Long userId, Long vehicleId, LocalDate startDate, LocalDate endDate, BigDecimal totalCost) {
        this.userId = userId; this.vehicleId = vehicleId;
        this.startDate = startDate; this.endDate = endDate; this.totalCost = totalCost;
    }
    public void cancel() { status = Status.CANCELLED; }
    public Long getId() { return id; }
    public Long getUserId() { return userId; }
    public Long getVehicleId() { return vehicleId; }
    public LocalDate getStartDate() { return startDate; }
    public LocalDate getEndDate() { return endDate; }
    public BigDecimal getTotalCost() { return totalCost; }
    public Status getStatus() { return status; }
}
