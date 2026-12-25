package com.sakib.splitSense.repository;

import com.sakib.splitSense.model.PasswordReset;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface PasswordResetRepository extends JpaRepository<PasswordReset, Long> {
    // the lock stops parallel requests from getting extra guesses
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select r from PasswordReset r where r.userId = :id")
    Optional<PasswordReset> lockByUserId(@Param("id") Long id);
}
