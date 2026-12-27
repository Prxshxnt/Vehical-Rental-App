package com.example.vehiclerental.vehicle;

import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

public interface VehicleRepository extends JpaRepository<Vehicle, Long> {
    @Query("select v from Vehicle v where lower(v.name) like lower(concat('%', :q, '%')) "
         + "and (:type = '' or lower(v.type) = lower(:type))")
    Page<Vehicle> search(@Param("q") String q, @Param("type") String type, Pageable page);
}
