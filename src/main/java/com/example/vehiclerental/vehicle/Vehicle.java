package com.example.vehiclerental.vehicle;

import java.math.BigDecimal;
import jakarta.persistence.*;

@Entity @Table(name = "vehicles")
public class Vehicle implements java.io.Serializable {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private String type;
    private BigDecimal pricePerDay;
    private boolean available;

    protected Vehicle() {}
    public Vehicle(String name, String type, BigDecimal pricePerDay, boolean available) {
        update(name, type, pricePerDay, available);
    }
    public void update(String name, String type, BigDecimal pricePerDay, boolean available) {
        this.name = name; this.type = type; this.pricePerDay = pricePerDay; this.available = available;
    }
    public Long getId() { return id; }
    public String getName() { return name; }
    public String getType() { return type; }
    public BigDecimal getPricePerDay() { return pricePerDay; }
    public boolean isAvailable() { return available; }
}
