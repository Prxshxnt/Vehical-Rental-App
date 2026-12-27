package com.example.vehiclerental.booking;

import static org.junit.jupiter.api.Assertions.*;

import com.example.vehiclerental.user.*;
import com.example.vehiclerental.vehicle.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.dao.DataIntegrityViolationException;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Testcontainers
class OverlapTest {
    @Container @ServiceConnection
    static PostgreSQLContainer<?> db = new PostgreSQLContainer<>("postgres:16");

    @Autowired UserRepository users;
    @Autowired VehicleRepository vehicles;
    @Autowired BookingRepository bookings;

    @Test
    void databaseRejectsOverlap() {
        Long u = users.save(new User("A", "a@test.com", "x", Role.USER)).getId();
        Long v = vehicles.save(new Vehicle("Swift", "Car", BigDecimal.TEN, true)).getId();
        LocalDate d = LocalDate.of(2027, 1, 10);
        bookings.saveAndFlush(new Booking(u, v, d, d.plusDays(2), BigDecimal.TEN));
        assertThrows(DataIntegrityViolationException.class, () ->
                bookings.saveAndFlush(new Booking(u, v, d.plusDays(2), d.plusDays(4), BigDecimal.TEN)));
    }
}
