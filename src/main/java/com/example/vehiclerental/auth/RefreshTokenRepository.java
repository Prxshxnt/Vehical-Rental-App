package com.example.vehiclerental.auth;

import java.util.Optional;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {
    Optional<RefreshToken> findByTokenHash(String tokenHash);

    // returns 0 if another request already used this token
    @Modifying
    @Query("delete from RefreshToken t where t.id = :id")
    int consume(@Param("id") Long id);
}
