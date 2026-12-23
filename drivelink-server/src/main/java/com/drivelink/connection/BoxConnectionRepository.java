package com.drivelink.connection;

import jakarta.persistence.LockModeType;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

public interface BoxConnectionRepository extends JpaRepository<BoxConnection, UUID> {

    Optional<BoxConnection> findByUserId(UUID userId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from BoxConnection c where c.userId = :userId")
    Optional<BoxConnection> findByUserIdForUpdate(UUID userId);
}
