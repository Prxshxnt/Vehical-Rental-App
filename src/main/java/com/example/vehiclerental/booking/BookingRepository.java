package com.example.vehiclerental.booking;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    List<Booking> findByUserId(Long userId);

    @org.springframework.data.jpa.repository.Modifying
    @org.springframework.data.jpa.repository.Query(nativeQuery = true, value = "update bookings set status = 'CONFIRMED' where id = ?1 and status = 'PENDING'")
    int confirm(Long id);

    @org.springframework.transaction.annotation.Transactional
    @org.springframework.data.jpa.repository.Modifying
    @org.springframework.data.jpa.repository.Query(nativeQuery = true, value =
            "update bookings set status = 'CANCELLED' where status = 'PENDING' and created_at < now() - interval '15 minutes'")
    void expirePending();
}
