
package com.tomato.live.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import com.tomato.live.entity.Order;
import com.tomato.live.entity.DispatchStatus;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    Optional<Order> findByIdempotencyKey(String idempotencyKey);

    List<Order> findByDispatchStatus(DispatchStatus dispatchStatus);

    List<Order> findByDispatchStatusAndOfferExpiresAtBefore(
            DispatchStatus dispatchStatus,
            LocalDateTime currentTime
    );

    @Query(value = "SELECT * FROM orders WHERE id = :id FOR UPDATE", nativeQuery = true)
    Optional<Order> findByIdForUpdate(@Param("id") Long id);
}
